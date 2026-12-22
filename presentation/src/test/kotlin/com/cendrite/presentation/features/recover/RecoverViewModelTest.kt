package com.cendrite.presentation.features.recover

import com.cendrite.application.contracts.services.AccountKeyPair
import com.cendrite.application.contracts.services.IAccountKey
import com.cendrite.application.features.authentication.queries.getrecoverywordlist.GetRecoveryWordlistQueryHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecoverViewModelTest {
    private lateinit var viewModel: RecoverViewModel

    @Before
    fun start() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = RecoverViewModel(GetRecoveryWordlistQueryHandler(FakeAccountKey()))
    }

    @After
    fun stop() = Dispatchers.resetMain()

    @Test
    fun `loads the word list`() {
        assertEquals(listOf("abandon", "about"), viewModel.state.value.wordlist)
    }

    @Test
    fun `typing changes one word`() {
        viewModel.setWords(2, "about")

        assertEquals("about", viewModel.state.value.words[2])
        assertEquals(1, viewModel.state.value.words.count { it.isNotEmpty() })
    }

    @Test
    fun `a pasted phrase fills the boxes`() {
        viewModel.setWords(0, "  one two three\nfour five six seven eight nine ten eleven twelve ")

        assertEquals("one two three four five six seven eight nine ten eleven twelve", joinedWords())
    }

    @Test
    fun `words pasted past the last box are dropped`() {
        viewModel.setWords(10, "eleven twelve thirteen")

        assertEquals(12, viewModel.state.value.words.size)
        assertEquals(listOf("eleven", "twelve"), viewModel.state.value.words.takeLast(2))
    }

    @Test
    fun `recover marks unknown words until they change`() {
        viewModel.setWords(0, List(11) { "abandon" }.joinToString(" ") + " wrong")

        viewModel.recover()
        assertEquals(setOf(11), viewModel.state.value.invalid)
        assertNotNull(viewModel.state.value.error)

        viewModel.setWords(11, "about")
        assertEquals(emptySet<Int>(), viewModel.state.value.invalid)
        assertNull(viewModel.state.value.error)
    }

    private fun joinedWords(): String = viewModel.state.value.words.joinToString(" ")

    private class FakeAccountKey : IAccountKey {
        override fun getRecoveryWordlist(): List<String> = listOf("abandon", "about")

        override fun generateRecoveryPhrase(): List<String> = error("Not used")

        override fun isValidRecoveryPhrase(words: List<String>): Boolean = error("Not used")

        override fun deriveAccountKey(words: List<String>): AccountKeyPair = error("Not used")

        override fun signSignupChallenge(accountKey: AccountKeyPair, challenge: ByteArray): String = error("Not used")

        override fun signRecoveryChallenge(accountKey: AccountKeyPair, challenge: ByteArray): String = error("Not used")

        override fun signDeviceApproval(
            accountKey: AccountKeyPair,
            devicePublicKey: ByteArray,
            signalIdentityKey: ByteArray,
        ): String = error("Not used")

        override fun signAccountRotation(newAccountKey: AccountKeyPair, oldAccountPublicKey: ByteArray): String =
            error("Not used")
    }
}
