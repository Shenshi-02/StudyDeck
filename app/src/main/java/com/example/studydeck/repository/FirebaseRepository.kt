package com.example.studydeck.repository

import com.example.studydeck.models.Deck
import com.example.studydeck.models.Flashcard
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import java.util.Date

class FirebaseRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Flat (root-level) collections: users, decks, cards, subjects, studySessions.
    // Every doc except users/{uid} stores a "userId" field for ownership.
    private val decksCol = db.collection("decks")
    private val cardsCol = db.collection("cards")
    private val subjectsCol = db.collection("subjects")
    private val sessionsCol = db.collection("studySessions")

    private fun DocumentSnapshot.createdMillis(): Long =
        getTimestamp("createdAt")?.toDate()?.time ?: Long.MAX_VALUE

    fun listenToDecks(onResult: (List<Deck>, String?) -> Unit): ListenerRegistration? {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(emptyList(), "Please log in first")
            return null
        }

        return decksCol
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onResult(emptyList(), dbMessage(error))
                    return@addSnapshotListener
                }
                val decks = snapshot?.documents?.sortedByDescending { it.createdMillis() }?.mapNotNull { it.toDeck() } ?: emptyList()
                onResult(decks, null)
            }
    }

    fun getDeck(deckId: String, onResult: (Deck?, String?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(null, "Please log in first")
            return
        }

        decksCol.document(deckId).get()
            .addOnSuccessListener { document ->
                val deck = document.toDeck()
                if (deck != null) onResult(deck, null) else onResult(null, "Deck not found")
            }
            .addOnFailureListener { error -> onResult(null, dbMessage(error)) }
    }

    fun createDeck(
        title: String,
        subject: String,
        description: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(false, "Please log in first")
            return
        }

        ensureSubject(uid, subject) { subjectId, subjectError ->
            if (subjectId == null) {
                onResult(false, subjectError)
                return@ensureSubject
            }

            val deck = hashMapOf<String, Any>(
                "userId" to uid,
                "title" to title.trim(),
                "subjectId" to subjectId,
                "subject" to subject.trim(),
                "description" to description.trim(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            decksCol
                .add(deck)
                .addOnSuccessListener { onResult(true, null) }
                .addOnFailureListener { error -> onResult(false, dbMessage(error)) }
        }
    }

    fun updateDeck(
        deckId: String,
        title: String,
        subject: String,
        description: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(false, "Please log in first")
            return
        }

        ensureSubject(uid, subject) { subjectId, subjectError ->
            if (subjectId == null) {
                onResult(false, subjectError)
                return@ensureSubject
            }

            val updates = mapOf<String, Any>(
                "title" to title.trim(),
                "subjectId" to subjectId,
                "subject" to subject.trim(),
                "description" to description.trim(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            decksCol.document(deckId)
                .update(updates)
                .addOnSuccessListener { onResult(true, null) }
                .addOnFailureListener { error -> onResult(false, dbMessage(error)) }
        }
    }
    fun deleteDeck(deckId: String, onResult: (Boolean, String?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(false, "Please log in first")
            return
        }

        val deckRef = decksCol.document(deckId)
        cardsCol.whereEqualTo("userId", uid).whereEqualTo("deckId", deckId).get()
            .addOnSuccessListener { cards ->
                val batch = db.batch()
                cards.documents.forEach { batch.delete(it.reference) }
                batch.delete(deckRef)
                batch.commit()
                    .addOnSuccessListener { onResult(true, null) }
                    .addOnFailureListener { error -> onResult(false, dbMessage(error)) }
            }
            .addOnFailureListener { error -> onResult(false, dbMessage(error)) }
    }
    fun listenToCards(deckId: String, onResult: (List<Flashcard>, String?) -> Unit): ListenerRegistration? {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(emptyList(), "Please log in first")
            return null
        }

        return cardsCol
            .whereEqualTo("userId", uid)
            .whereEqualTo("deckId", deckId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onResult(emptyList(), dbMessage(error))
                    return@addSnapshotListener
                }
                val cards = snapshot?.documents?.sortedBy { it.createdMillis() }?.mapNotNull { it.toCard() } ?: emptyList()
                onResult(cards, null)
            }
    }

    fun getCard(deckId: String, cardId: String, onResult: (Flashcard?, String?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(null, "Please log in first")
            return
        }

        cardsCol.document(cardId).get()
            .addOnSuccessListener { document ->
                val card = document.toCard()
                if (card != null) onResult(card, null) else onResult(null, "Flashcard not found")
            }
            .addOnFailureListener { error -> onResult(null, dbMessage(error)) }
    }

    fun addCard(
        deckId: String,
        question: String,
        answer: String,
        choices: List<String>,
        onResult: (Boolean, String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(false, "Please log in first")
            return
        }

        val card = hashMapOf<String, Any>(
            "userId" to uid,
            "deckId" to deckId,
            "question" to question.trim(),
            "answer" to answer.trim(),
            "choices" to choices,
            "createdAt" to FieldValue.serverTimestamp()
        )

        cardsCol
            .add(card)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { error -> onResult(false, dbMessage(error)) }
    }

    fun updateCard(
        deckId: String,
        cardId: String,
        question: String,
        answer: String,
        choices: List<String>,
        onResult: (Boolean, String?) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(false, "Please log in first")
            return
        }

        val updates = mapOf<String, Any>(
            "question" to question.trim(),
            "answer" to answer.trim(),
            "choices" to choices
        )

        cardsCol.document(cardId)
            .update(updates)
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { error -> onResult(false, dbMessage(error)) }
    }

    fun deleteCard(deckId: String, cardId: String, onResult: (Boolean, String?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) {
            onResult(false, "Please log in first")
            return
        }

        cardsCol.document(cardId)
            .delete()
            .addOnSuccessListener { onResult(true, null) }
            .addOnFailureListener { error -> onResult(false, dbMessage(error)) }
    }

    private fun ensureSubject(uid: String, subject: String, onResult: (String?, String?) -> Unit) {
        val name = subject.trim()
        if (name.isEmpty()) {
            onResult("", null)
            return
        }

        subjectsCol.whereEqualTo("userId", uid).whereEqualTo("name", name).limit(1).get()
            .addOnSuccessListener { snapshot ->
                val existing = snapshot.documents.firstOrNull()
                if (existing != null) {
                    onResult(existing.id, null)
                    return@addOnSuccessListener
                }

                val newSubject = hashMapOf<String, Any>(
                    "userId" to uid,
                    "name" to name,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                subjectsCol
                    .add(newSubject)
                    .addOnSuccessListener { ref -> onResult(ref.id, null) }
                    .addOnFailureListener { error -> onResult(null, dbMessage(error)) }
            }
            .addOnFailureListener { error -> onResult(null, dbMessage(error)) }
    }


    fun recordStudySession(
        deckId: String,
        deckTitle: String,
        cardsReviewed: Int,
        totalCards: Int,
        startedAtMillis: Long
    ) {
        val uid = auth.currentUser?.uid ?: return
        if (cardsReviewed <= 0) return

        val session = hashMapOf<String, Any>(
            "userId" to uid,
            "deckId" to deckId,
            "deckTitle" to deckTitle,
            "cardsReviewed" to cardsReviewed,
            "totalCards" to totalCards,
            "startedAt" to Timestamp(Date(startedAtMillis)),
            "endedAt" to FieldValue.serverTimestamp()
        )
        sessionsCol.add(session)
    }


    private fun DocumentSnapshot.toDeck(): Deck? {
        if (!exists()) return null
        return Deck(
            id = id,
            title = getString("title") ?: return null,
            subject = getString("subject") ?: "General",
            description = getString("description") ?: "",
            subjectId = getString("subjectId") ?: ""
        )
    }

    private fun DocumentSnapshot.toCard(): Flashcard? {
        if (!exists()) return null
        return Flashcard(
            id = id,
            question = getString("question") ?: return null,
            answer = getString("answer") ?: return null,
            choices = (get("choices") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
            createdAt = getTimestamp("createdAt")?.toDate()?.time ?: 0L
        )
    }

    private fun dbMessage(error: Exception): String {
        val denied = error is FirebaseFirestoreException &&
            error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
        return if (denied) {
            "Permission denied. Check your Firestore rules."
        } else {
            error.localizedMessage ?: "Something went wrong"
        }
    }
}