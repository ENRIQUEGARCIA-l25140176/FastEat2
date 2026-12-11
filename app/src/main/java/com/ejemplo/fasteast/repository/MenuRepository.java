package com.ejemplo.fasteast.repository;

import android.net.Uri;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.ejemplo.fasteast.model.MenuItem;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MenuRepository {
    private static final String COLLECTION_MENU = "menu_items";

    private final FirebaseFirestore firestore;
    private final FirebaseStorage storage;

    public MenuRepository() {
        this.firestore = FirebaseFirestore.getInstance();
        this.storage = FirebaseStorage.getInstance();
    }

    public LiveData<List<MenuItem>> getAvailableMenuItems() {
        MutableLiveData<List<MenuItem>> liveData = new MutableLiveData<>();
        firestore.collection(COLLECTION_MENU)
                .whereEqualTo("disponible", true)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) {
                        liveData.setValue(new ArrayList<>());
                        return;
                    }
                    List<MenuItem> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        MenuItem item = doc.toObject(MenuItem.class);
                        if (item != null) {
                            if (item.getId() == null || item.getId().isEmpty()) {
                                item.setId(doc.getId());
                            }
                            list.add(item);
                        }
                    }
                    liveData.setValue(list);
                });
        return liveData;
    }

    public void uploadDishImage(Uri imageUri, UploadCallback callback) {
        String fileName = "menu_photos/" + UUID.randomUUID() + ".jpg";
        StorageReference ref = storage.getReference().child(fileName);
        ref.putFile(imageUri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful()) {
                        throw task.getException();
                    }
                    return ref.getDownloadUrl();
                })
                .addOnSuccessListener(uri -> callback.onSuccess(uri.toString()))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public interface UploadCallback {
        void onSuccess(String downloadUrl);
        void onError(String errorMessage);
    }
}