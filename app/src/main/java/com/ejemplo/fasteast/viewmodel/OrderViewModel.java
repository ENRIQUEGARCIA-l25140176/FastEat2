package com.ejemplo.fasteast.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.ejemplo.fasteast.model.Order;
import com.ejemplo.fasteast.repository.OrderRepository;
import java.util.List;

public class OrderViewModel extends ViewModel {
    private final OrderRepository orderRepository;
    private final MutableLiveData<String> orderMessage = new MutableLiveData<>();

    public OrderViewModel() {
        this.orderRepository = new OrderRepository();
    }

    public LiveData<List<Order>> getOrdersByUser(String userId) {
        return orderRepository.getOrdersByUser(userId);
    }

    public LiveData<String> getOrderMessage() {
        return orderMessage;
    }

    public void createOrder(Order order) {
        orderRepository.createOrder(order, new OrderRepository.OrderCallback() {
            @Override
            public void onSuccess(String orderId) {
                orderMessage.setValue("Pedido creado: " + orderId);
            }

            @Override
            public void onError(String errorMessage) {
                orderMessage.setValue("Error al crear pedido: " + errorMessage);
            }
        });
    }

    public void updateOrderStatus(String orderId, String newStatus) {
        orderRepository.updateOrderStatus(orderId, newStatus, new OrderRepository.OrderCallback() {
            @Override
            public void onSuccess(String id) {
                orderMessage.setValue("Estado actualizado a: " + newStatus);
            }

            @Override
            public void onError(String errorMessage) {
                orderMessage.setValue("Error al actualizar estado: " + errorMessage);
            }
        });
    }
}