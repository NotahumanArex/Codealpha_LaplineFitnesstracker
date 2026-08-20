package com.arex.lapline.repository

import androidx.lifecycle.MutableLiveData
import com.arex.lapline.model.Entry
import com.arex.lapline.model.Goals
import com.arex.lapline.util.DateUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query

/**
 * Data layer backed by Firebase.
 *
 * Data shape in Firestore:
 *   users/{uid}/entries/{entryId}   — one doc per logged activity
 *   users/{uid}/meta/goals          — single doc holding the daily goals
 *
 * Auth is anonymous: each install gets a stable uid (kept by Firebase across
 * app restarts) so data persists and syncs without requiring a login screen.
 */
class FitnessRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    val entries = MutableLiveData<List<Entry>>(emptyList())
    val goals = MutableLiveData(Goals())
    val isReady = MutableLiveData(false)

    private var entriesListener: ListenerRegistration? = null
    private var goalsListener: ListenerRegistration? = null

    /** Signs in anonymously if needed, then attaches realtime listeners. */
    fun start() {
        val current = auth.currentUser
        if (current != null) {
            attachListeners(current.uid)
            return
        }
        auth.signInAnonymously()
            .addOnSuccessListener { result ->
                result.user?.uid?.let { attachListeners(it) }
            }
            .addOnFailureListener {
                isReady.value = false
            }
    }

    private fun attachListeners(uid: String) {
        val entriesRef = db.collection("users").document(uid)
            .collection("entries")
            .whereGreaterThanOrEqualTo("date", DateUtils.dateNDaysAgo(6))
            .orderBy("date")
            .orderBy("timestamp", Query.Direction.DESCENDING)

        entriesListener?.remove()
        entriesListener = entriesRef.addSnapshotListener { snapshot, _ ->
            if (snapshot == null) return@addSnapshotListener
            entries.value = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Entry::class.java)?.apply { id = doc.id }
            }
            isReady.value = true
        }

        val goalsRef = db.collection("users").document(uid)
            .collection("meta").document("goals")

        goalsListener?.remove()
        goalsListener = goalsRef.addSnapshotListener { snapshot, _ ->
            val g = snapshot?.toObject(Goals::class.java)
            if (g != null) goals.value = g
        }
    }

    fun addEntry(entry: Entry) {
        val uid = auth.currentUser?.uid ?: return
        val ref = db.collection("users").document(uid).collection("entries").document()
        entry.id = ref.id
        ref.set(entry)
    }

    fun deleteEntry(entryId: String) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).collection("entries").document(entryId).delete()
    }

    fun saveGoals(newGoals: Goals) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).collection("meta").document("goals")
            .set(newGoals)
    }

    fun stop() {
        entriesListener?.remove()
        goalsListener?.remove()
    }
}
