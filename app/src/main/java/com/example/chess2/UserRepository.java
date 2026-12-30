package com.example.chess2;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;

public class UserRepository {
    private FirebaseFirestore db;

    public UserRepository() {
        db = FirebaseFirestore.getInstance();
    }
    public Task<Void> saveUser(User user) {
        return db.collection("users")
                .document(user.getUid())
                .set(user);
    }
    public Task<DocumentSnapshot> getUser(String uid) {
        return db.collection("users")
                .document(uid)
                .get();
    }
}
