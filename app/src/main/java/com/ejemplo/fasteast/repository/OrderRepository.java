package com.ejemplo.fasteast.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.ejemplo.fasteast.model.Order;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {
    private static final String COLLECTION_ORDERS = "ordenes";

    private final FirebaseFirestore firestore;

    public OrderRepository() {
        this.firestore = FirebaseFirestore.getInstance();
    }

    public void createOrder(Order order, OrderCallback callback) {
        String docId = (order.getId() != null && !order.getId().isEmpty())
                ? order.getId()
                : firestore.collection(COLLECTION_ORDERS).document().getId();
        order.setId(docId);

        firestore.collection(COLLECTION_ORDERS)
                .document(docId)
                .set(order)
                .addOnSuccessListener(unused -> callback.onSuccess(docId))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public LiveData<List<Order>> getOrdersByUser(String userId) {
        MutableLiveData<List<Order>> liveData = new MutableLiveData<>();
        firestore.collection(COLLECTION_ORDERS)
                .whereEqualTo("usuario_id", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null || snapshots == null) {
                        liveData.setValue(new ArrayList<>());
                        return;
                    }
                    List<Order> orders = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        Order order = doc.toObject(Order.class);
                        if (order != null) {
                            if (order.getId() == null || order.getId().isEmpty()) {
                                order.setId(doc.getId());
                            }
                            orders.add(order);
                        }
                    }
                    liveData.setValue(orders);
                });
        return liveData;
    }

    public void updateOrderStatus(String orderId, String newStatus, OrderCallback callback) {
        firestore.collection(COLLECTION_ORDERS)
                .document(orderId)
                .update("estatus", newStatus)
                .addOnSuccessListener(unused -> callback.onSuccess(orderId))
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public interface OrderCallback {
        void onSuccess(String orderId);
        void onError(String errorMessage);
    }
}