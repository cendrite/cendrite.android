package com.cendrite.infrastructure.services

import com.cendrite.application.contracts.providers.CreatePreKeyBundleRequest
import com.cendrite.application.contracts.providers.IKeyStoreProvider
import com.cendrite.application.contracts.providers.PublicPreKey
import com.cendrite.application.contracts.services.IKeyGenerator
import com.cendrite.application.contracts.services.SignalIdentity
import com.cendrite.domain.common.Result
import com.cendrite.domain.encryption.EcPreKey
import com.cendrite.domain.encryption.IdentityKeys
import com.cendrite.domain.encryption.KyberPreKey
import com.cendrite.domain.encryption.SignedPreKey
import com.cendrite.infrastructure.interfaces.IProtocolStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.signal.libsignal.protocol.IdentityKeyPair
import org.signal.libsignal.protocol.ecc.ECKeyPair
import org.signal.libsignal.protocol.ecc.ECPrivateKey
import org.signal.libsignal.protocol.kem.KEMKeyPair
import org.signal.libsignal.protocol.kem.KEMKeyType
import org.signal.libsignal.protocol.state.KyberPreKeyRecord
import java.security.SecureRandom
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Base64
import javax.inject.Inject

internal class KeyGenerator @Inject constructor(
    private val keyStoreProvider: IKeyStoreProvider,
    private val protocolStore: IProtocolStore,
) : IKeyGenerator {
    override fun generateIdentity(): SignalIdentity {
        val identityKeyPair = IdentityKeyPair.generate()

        return SignalIdentity(
            publicKey = toBase64(identityKeyPair.publicKey.serialize()),
            privateKey = toBase64(identityKeyPair.privateKey.serialize()),
        )
    }

    override suspend fun generateKeyBundle(connectionId: String, identity: SignalIdentity): Result<Unit> =
        withContext(Dispatchers.IO) {
            val identityPrivateKey = ECPrivateKey(fromBase64(identity.privateKey))
            val registrationId = randomNumber(MAX_REGISTRATION_ID)
            val baseKeyId = randomNumber(MAX_BASE_KEY_ID)
            val signedPreKeyTimestamp = Instant.now().truncatedTo(ChronoUnit.MILLIS)

            val signedPreKeyPair = ECKeyPair.generate()
            val signedPreKey = SignedPreKey(
                keyId = baseKeyId,
                publicKey = signedPreKeyPair.publicKey.serialize(),
                privateKey = signedPreKeyPair.privateKey.serialize(),
                signature = identityPrivateKey.calculateSignature(signedPreKeyPair.publicKey.serialize()),
                createdAt = signedPreKeyTimestamp,
            )

            val ecPreKeys = generatePreKeys(baseKeyId + 1, PRE_KEY_COUNT)

            val kyberKeyPair = KEMKeyPair.generate(KEMKeyType.KYBER_1024)
            val kyberPreKeyPublic = kyberKeyPair.publicKey.serialize()
            val kyberPreKeySignature = identityPrivateKey.calculateSignature(kyberPreKeyPublic)
            val kyberPreKey = KyberPreKeyRecord(
                baseKeyId.toInt(),
                signedPreKeyTimestamp.toEpochMilli(),
                kyberKeyPair,
                kyberPreKeySignature,
            )

            val uploadResult = keyStoreProvider.createKeyBundle(
                CreatePreKeyBundleRequest(
                    accessKey = connectionId,
                    identityKey = identity.publicKey,
                    registrationId = registrationId,
                    signedPreKeyId = baseKeyId,
                    signedPreKeyPublic = toBase64(signedPreKey.publicKey),
                    signedPreKeySignature = toBase64(signedPreKey.signature),
                    signedPreKeyTimestamp = signedPreKeyTimestamp,
                    preKeys = ecPreKeys.map { PublicPreKey(it.id, toBase64(it.publicKey)) },
                    kyberPreKeyId = baseKeyId,
                    kyberPreKeyPublic = toBase64(kyberPreKeyPublic),
                    kyberPreKeySignature = toBase64(kyberPreKeySignature),
                ),
            )

            if (uploadResult is Result.Success) {
                protocolStore.createKeyBundle(
                    identityKeys = IdentityKeys(
                        id = IDENTITY_KEYS_ID,
                        registrationId = registrationId,
                        identityKeyPublic = fromBase64(identity.publicKey),
                        identityKeyPrivate = fromBase64(identity.privateKey),
                    ),
                    signedPreKey = signedPreKey,
                    ecPreKeys = ecPreKeys,
                    kyberPreKey = KyberPreKey(baseKeyId, kyberPreKey.serialize()),
                )
            }

            uploadResult
        }

    override fun generatePreKeys(startId: Long, count: Int): List<EcPreKey> = List(count) { index ->
        val preKeyPair = ECKeyPair.generate()

        EcPreKey(
            id = startId + index,
            privateKey = preKeyPair.privateKey.serialize(),
            publicKey = preKeyPair.publicKey.serialize(),
        )
    }

    private fun randomNumber(max: Int): Long = SecureRandom().nextInt(max) + 1L

    private fun toBase64(bytes: ByteArray): String = Base64.getEncoder().encodeToString(bytes)

    private fun fromBase64(value: String): ByteArray = Base64.getDecoder().decode(value)

    private companion object {
        const val IDENTITY_KEYS_ID = 1L
        const val PRE_KEY_COUNT = 100
        const val MAX_REGISTRATION_ID = 16380
        const val MAX_BASE_KEY_ID = 999_999
    }
}
