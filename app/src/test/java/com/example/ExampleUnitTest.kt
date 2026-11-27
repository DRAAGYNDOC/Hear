package com.example

import com.example.speech.LanguageTranslator
import com.example.speech.SupportedLanguage
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testLanguageTranslationForSevenLanguages() {
    val languages = listOf(
      SupportedLanguage.ENGLISH,
      SupportedLanguage.HINDI,
      SupportedLanguage.MALAYALAM,
      SupportedLanguage.TAMIL,
      SupportedLanguage.KANNADA,
      SupportedLanguage.TELUGU,
      SupportedLanguage.BANGLA
    )

    assertEquals(7, languages.size)

    // Test greeting translation from English to Hindi, Malayalam, Tamil, Kannada, Telugu, Bangla
    val hindi = LanguageTranslator.translate("hello", SupportedLanguage.ENGLISH, SupportedLanguage.HINDI)
    val malayalam = LanguageTranslator.translate("hello", SupportedLanguage.ENGLISH, SupportedLanguage.MALAYALAM)
    val tamil = LanguageTranslator.translate("hello", SupportedLanguage.ENGLISH, SupportedLanguage.TAMIL)
    val kannada = LanguageTranslator.translate("hello", SupportedLanguage.ENGLISH, SupportedLanguage.KANNADA)
    val telugu = LanguageTranslator.translate("hello", SupportedLanguage.ENGLISH, SupportedLanguage.TELUGU)
    val bangla = LanguageTranslator.translate("hello", SupportedLanguage.ENGLISH, SupportedLanguage.BANGLA)

    assertTrue(hindi.isNotEmpty())
    assertTrue(malayalam.isNotEmpty())
    assertTrue(tamil.isNotEmpty())
    assertTrue(kannada.isNotEmpty())
    assertTrue(telugu.isNotEmpty())
    assertTrue(bangla.isNotEmpty())
  }
}
