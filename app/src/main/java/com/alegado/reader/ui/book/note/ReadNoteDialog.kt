package com.alegado.reader.ui.book.note

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import com.alegado.reader.R
import com.alegado.reader.base.BaseDialogFragment
import com.alegado.reader.data.appDb
import com.alegado.reader.data.entities.ReadNote
import com.alegado.reader.databinding.DialogBookmarkBinding
import com.alegado.reader.lib.theme.primaryColor
import com.alegado.reader.utils.setLayout
import com.alegado.reader.utils.toastOnUi
import com.alegado.reader.utils.viewbindingdelegate.viewBinding
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 添加/编辑阅读想法
 */
class ReadNoteDialog() : BaseDialogFragment(R.layout.dialog_bookmark, true) {

    constructor(
        bookName: String,
        bookAuthor: String,
        chapterIndex: Int,
        chapterTitle: String,
        excerpt: String
    ) : this() {
        arguments = Bundle().apply {
            putString("bookName", bookName)
            putString("bookAuthor", bookAuthor)
            putInt("chapterIndex", chapterIndex)
            putString("chapterTitle", chapterTitle)
            putString("excerpt", excerpt)
        }
    }

    constructor(note: ReadNote) : this() {
        arguments = Bundle().apply {
            putLong("noteId", note.id)
            putString("bookName", note.bookName)
            putString("bookAuthor", note.bookAuthor)
            putInt("chapterIndex", note.chapterIndex)
            putString("chapterTitle", note.chapterTitle)
            putString("excerpt", note.excerpt)
            putString("content", note.content)
            putLong("createTime", note.createTime)
        }
    }

    private val binding by viewBinding(DialogBookmarkBinding::bind)

    override fun onStart() {
        super.onStart()
        setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun onFragmentCreated(view: View, savedInstanceState: Bundle?) {
        binding.toolBar.setBackgroundColor(primaryColor)
        val args = arguments ?: run { dismiss(); return }
        binding.tvFooterLeft.visibility = View.GONE
        binding.toolBar.setTitle(R.string.add_note)
        binding.tvChapterName.text = args.getString("chapterTitle").orEmpty()
        binding.editBookText.setText(args.getString("excerpt").orEmpty())
        binding.editContent.setText(args.getString("content").orEmpty())
        binding.editContent.hint = getString(R.string.note_content_hint)
        binding.tvCancel.setOnClickListener { dismiss() }
        binding.tvOk.setOnClickListener {
            val excerpt = binding.editBookText.text?.toString().orEmpty().trim()
            val content = binding.editContent.text?.toString().orEmpty().trim()
            if (excerpt.isEmpty() && content.isEmpty()) {
                toastOnUi(R.string.note_empty)
                return@setOnClickListener
            }
            val noteId = args.getLong("noteId", 0L)
            val note = ReadNote(
                id = noteId,
                bookName = args.getString("bookName").orEmpty(),
                bookAuthor = args.getString("bookAuthor").orEmpty(),
                chapterIndex = args.getInt("chapterIndex"),
                chapterTitle = args.getString("chapterTitle").orEmpty(),
                excerpt = excerpt,
                content = content,
                createTime = args.getLong("createTime", System.currentTimeMillis())
            )
            viewLifecycleOwner.lifecycleScope.launch {
                withContext(IO) {
                    if (noteId > 0) appDb.readNoteDao.update(note) else appDb.readNoteDao.insert(note)
                }
                dismiss()
            }
        }
    }
}
