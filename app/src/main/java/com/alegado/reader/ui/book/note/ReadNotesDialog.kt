package com.alegado.reader.ui.book.note

import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.alegado.reader.R
import com.alegado.reader.base.BaseDialogFragment
import com.alegado.reader.data.appDb
import com.alegado.reader.data.entities.ReadNote
import com.alegado.reader.databinding.DialogReadNotesBinding
import com.alegado.reader.lib.dialogs.alert
import com.alegado.reader.lib.theme.accentColor
import com.alegado.reader.lib.theme.primaryTextColor
import com.alegado.reader.lib.theme.secondaryTextColor
import com.alegado.reader.utils.dpToPx
import com.alegado.reader.utils.externalCache
import com.alegado.reader.utils.setLayout
import com.alegado.reader.utils.share
import com.alegado.reader.utils.showDialogFragment
import com.alegado.reader.utils.toastOnUi
import com.alegado.reader.utils.viewbindingdelegate.viewBinding
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 当前书籍的想法/批注列表:支持分享、编辑、删除与导出 Markdown
 */
class ReadNotesDialog : BaseDialogFragment(R.layout.dialog_read_notes, true) {

    companion object {
        fun newInstance(bookName: String, bookAuthor: String): ReadNotesDialog {
            return ReadNotesDialog().apply {
                arguments = Bundle().apply {
                    putString("bookName", bookName)
                    putString("bookAuthor", bookAuthor)
                }
            }
        }
    }

    private val binding by viewBinding(DialogReadNotesBinding::bind)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    override fun onStart() {
        super.onStart()
        setLayout((resources.displayMetrics.widthPixels * 0.92f).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun onFragmentCreated(view: View, savedInstanceState: Bundle?) {
        val args = arguments ?: run { dismiss(); return }
        val bookName = args.getString("bookName").orEmpty()
        val bookAuthor = args.getString("bookAuthor").orEmpty()
        binding.tvClose.setOnClickListener { dismiss() }
        binding.tvExport.setOnClickListener { exportMarkdown(bookName) }
        loadNotes(bookName)
    }

    private fun loadNotes(bookName: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            val notes = withContext(IO) { appDb.readNoteDao.getByBook(bookName) }
            render(notes)
        }
    }

    private fun render(notes: List<ReadNote>) {
        binding.llNotes.removeAllViews()
        if (notes.isEmpty()) {
            binding.llNotes.addView(TextView(requireContext()).apply {
                text = getString(R.string.note_empty)
                setTextColor(secondaryTextColor)
                setPadding(0, 16f.dpToPx().toInt(), 0, 16f.dpToPx().toInt())
            })
            return
        }
        notes.forEach { note ->
            val container = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, 8f.dpToPx().toInt(), 0, 10f.dpToPx().toInt())
                isClickable = true
                setBackgroundResource(android.R.drawable.list_selector_background)
            }
            val header = SpannableStringBuilder().apply {
                append(note.chapterTitle.ifBlank { "第${note.chapterIndex + 1}章" })
                append("  ")
                val timeStart = length
                append(dateFormat.format(Date(note.createTime)))
                setSpan(StyleSpan(Typeface.NORMAL), timeStart, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            container.addView(TextView(requireContext()).apply {
                text = header
                setTextColor(accentColor)
                textSize = 13f
            })
            if (note.excerpt.isNotBlank()) {
                container.addView(TextView(requireContext()).apply {
                    text = "「${note.excerpt}」"
                    setTextColor(secondaryTextColor)
                    textSize = 13f
                    maxLines = 3
                    setPadding(0, 3f.dpToPx().toInt(), 0, 0)
                })
            }
            if (note.content.isNotBlank()) {
                container.addView(TextView(requireContext()).apply {
                    text = note.content
                    setTextColor(primaryTextColor)
                    textSize = 15f
                    setPadding(0, 4f.dpToPx().toInt(), 0, 0)
                })
            }
            container.setOnClickListener { showNoteActions(note) }
            binding.llNotes.addView(container)
        }
    }

    private fun showNoteActions(note: ReadNote) {
        alert(R.string.read_notes) {
            setMessage(note.content.ifBlank { note.excerpt })
            positiveButton(R.string.note_share) {
                val text = buildShareText(note)
                requireContext().share(text)
            }
            neutralButton(R.string.note_delete) {
                viewLifecycleOwner.lifecycleScope.launch {
                    withContext(IO) { appDb.readNoteDao.delete(note) }
                    loadNotes(note.bookName)
                }
            }
            negativeButton(R.string.edit) {
                showDialogFragment(ReadNoteDialog(note))
                dismiss()
            }
        }
    }

    private fun buildShareText(note: ReadNote): String {
        return buildString {
            if (note.excerpt.isNotBlank()) {
                append("「").append(note.excerpt).append("」\n")
            }
            if (note.content.isNotBlank()) {
                append(note.content).append("\n")
            }
            append("——《").append(note.bookName).append("》")
            if (note.chapterTitle.isNotBlank()) {
                append(" · ").append(note.chapterTitle)
            }
        }
    }

    private fun exportMarkdown(bookName: String) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                withContext(IO) {
                    val notes = appDb.readNoteDao.getByBook(bookName)
                    val md = buildString {
                        append("# 《").append(bookName).append("》读书笔记\n\n")
                        notes.forEach { note ->
                            append("## ").append(note.chapterTitle.ifBlank { "第${note.chapterIndex + 1}章" }).append("\n\n")
                            if (note.excerpt.isNotBlank()) {
                                note.excerpt.lineSequence().forEach { append("> ").append(it).append("\n") }
                                append("\n")
                            }
                            if (note.content.isNotBlank()) {
                                append(note.content).append("\n\n")
                            }
                        }
                    }
                    val dir = File(requireContext().externalCache, "notes").apply { mkdirs() }
                    val file = File(dir, "${bookName.ifBlank { "notes" }.replace(Regex("[\\\\/:*?\"<>|]"), "_").replace("..", "_")}.md")
                    file.writeText(md)
                    file
                }
            }.onSuccess { file ->
                requireContext().toastOnUi(getString(R.string.check_report_saved, file.name))
                requireContext().share(file, "text/markdown")
            }.onFailure {
                requireContext().toastOnUi(it.localizedMessage ?: getString(R.string.note_empty))
            }
        }
    }
}
