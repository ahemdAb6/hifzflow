package com.example.hifzflow.data.data_sources.remote
import com.example.hifzflow.domain.models.ReadingBookmark
import com.example.hifzflow.data.data_sources.local.entities.MistakeEntity
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import android.util.Log
class FirestoreSource @Inject constructor() {

    private val db = FirebaseFirestore.getInstance()
    fun saveBookmark(b: ReadingBookmark) {
        db.collection("progress")
            .document("bookmark")
            .set(
                mapOf(
                    "surahNumber" to b.surahNumber,
                    "ayahId" to b.ayahId,
                    "ayahNumber" to b.ayahNumber,
                    "surahName" to b.surahName
                )
            )
    }

    fun clearBookmark() {
        db.collection("progress").document("bookmark").delete()
    }
    fun saveMistake(m: MistakeEntity) {
        db.collection("mistakes")
            .document("${m.ayahId}_${m.wordIndex}")
            .set(
                mapOf(
                    "ayahId" to m.ayahId,
                    "surahNumber" to m.surahNumber,
                    "wordIndex" to m.wordIndex,
                    "mistakeCount" to m.mistakeCount,
                    "lastMistakeAt" to m.lastMistakeAt,
                    "nextReviewAt" to m.nextReviewAt
                )
            )
            .addOnSuccessListener { Log.d("HifzFirestore", "saved ${m.ayahId}") }
            .addOnFailureListener { Log.e("HifzFirestore", "FAILED", it) }
    }

    fun deleteMistakes(ayahId: Int) {
        db.collection("mistakes")
            .whereEqualTo("ayahId", ayahId)
            .get()
            .addOnSuccessListener { snap -> snap.documents.forEach { it.reference.delete() } }
    }

    fun saveFadeLevel(surahNumber: Int, level: Int) {
        db.collection("progress")
            .document("surah_$surahNumber")
            .set(mapOf("surahNumber" to surahNumber, "fadeLevel" to level))
    }
}