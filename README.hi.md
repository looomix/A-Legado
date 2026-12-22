<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**लोकल-फ़र्स्ट Android रीडर**

बुक सोर्स नियम · फ़ीड · ऑडियो रीडिंग · लोकल पढ़ना · बैकअप और सिंक

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](app/build.gradle)
[![Version](https://img.shields.io/badge/version-3.6.2-c08a3e?style=flat-square)](version.properties)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Español](README.es.md) | [Português](README.pt.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | **हिन्दी**</sub>

</div>

---

## परिचय

A-Legado, [gedoor/legado](https://github.com/gedoor/legado) (GPL-3.0) पर आधारित एक Android रीडर है। ऐप में कोई किताब, फ़ीड या ऑडियो/वीडियो सामग्री शामिल नहीं है; यह केवल नियम पार्सिंग, पढ़ने का लेआउट, टेक्स्ट-टू-स्पीच और लोकल डेटा प्रबंधन देता है। बुक सोर्स और सामग्री उपयोगकर्ता तय करता है; डेटा डिफ़ॉल्ट रूप से डिवाइस पर रहता है।

## सुविधाएँ

- कस्टम बुक और फ़ीड सोर्स: आयात/निर्यात, समूह प्रबंधन और बैच सत्यापन।
- ऑनलाइन सोर्स तथा लोकल TXT, EPUB, UMD, PDF और MOBI पढ़ना; TOC, टेक्स्ट रिप्लेसमेंट और शब्दकोश नियम कॉन्फ़िगर करें।
- सिस्टम TTS और ऑनलाइन HTTP TTS: कई आवाज़ें, प्री-कैश और मीडिया-की नियंत्रण।
- पढ़ने के आँकड़े और लक्ष्य, नोट्स, रंग थीम और पृष्ठभूमि छवियाँ।
- लोकल और WebDAV बैकअप/रीस्टोर; UI फ़ॉन्ट सिस्टम या बिल्ट-इन।

## भाषाएँ

सिस्टम का पालन करें या सीधे 11 भाषाओं में से चुनें, बदलाव तुरंत लागू होता है: 简体中文, 繁體中文, English, Français, Deutsch, Español, Português, 日本語, 한국어, Русский, हिन्दी. सिस्टम चुनने पर सामान्य क्षेत्रीय रूप अपने-आप पहचाने जाते हैं; असमर्थित भाषाएँ अंग्रेज़ी पर लौटती हैं।

## डाउनलोड

वर्तमान संस्करण: **v3.6.2**, Android 5.0 या उससे ऊपर आवश्यक है। GitHub रिलीज़ Assets में 5 APK (`universal`, `arm64-v8a`, `armeabi-v7a`, `x86_64`, `x86`) तथा `SHA256SUMS.txt` और `mapping-appRelease.zip` शामिल हैं।

कोई बुक सोर्स शामिल नहीं है; केवल वे स्रोत आयात करें जिन्हें उपयोग करने का आपको वैध अधिकार हो।

## बिल्ड

आवश्यकताएँ: JDK 17, Android SDK Platform 36, Gradle 8.14.4 (Wrapper शामिल)।

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
# वैकल्पिक: keystore.properties सेट करें (storeFile / storePassword / keyAlias / keyPassword)
./gradlew :app:assembleAppRelease
```

मुख्यभूमि चीन में मीरर के लिए `GRADLE_CN_MIRROR=1` सेट करें। संस्करण `version.properties` में प्रबंधित होता है; CI और Release वर्कफ़्लो `.github/workflows/` में हैं।

## अनुपालन और लाइसेंस

- यह परियोजना केवल लोकल पढ़ने और नियम पार्सिंग का टूल है; यह किसी किताब या ऑडियो/वीडियो सामग्री को शामिल, होस्ट या वितरित नहीं करती। स्रोतों और उपयोग की वैधता की ज़िम्मेदारी उपयोगकर्ता की है।
- पूरी शर्तें [चीनी-अंग्रेज़ी द्विभाषी अस्वीकरण](app/src/main/assets/disclaimer.md) में देखें।
- परियोजना **GPL-3.0** के अंतर्गत है; मूल कॉपीराइट और लाइसेंस नोटिस `LICENSE` तथा `app/src/main/assets/LICENSE.md` में, बिल्ट-इन फ़ॉन्ट लाइसेंस `app/src/main/assets/字体说明.md` में हैं।
