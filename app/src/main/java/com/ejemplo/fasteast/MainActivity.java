package com.ejemplo.fasteast;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;
import com.ejemplo.fasteast.model.MenuItem;
import com.ejemplo.fasteast.model.Order;
import com.ejemplo.fasteast.model.OrderItem;
import com.ejemplo.fasteast.repository.LocationRepository;
import com.ejemplo.fasteast.viewmodel.MenuViewModel;
import com.ejemplo.fasteast.viewmodel.OrderViewModel;
import com.google.firebase.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private TextView tvLocationStatus;
    private TextView tvMenuSummary;
    private TextView tvOrderTotal;
    private TextView tvOrderStatus;
    private LinearLayout containerMenuItems;
    private Button btnCheckRadius;
    private Button btnCreateOrder;

    private LocationRepository locationRepository;
    private MenuViewModel menuViewModel;
    private OrderViewModel orderViewModel;

    private boolean isWithinDeliveryRadius = false;
    private List<MenuItem> currentMenuItems = new ArrayList<>();
    private final Map<String, Integer> selectedQuantities = new HashMap<>();

    private final ActivityResultLauncher<String[]> permissionsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fineGranted = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarseGranted = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (Boolean.TRUE.equals(fineGranted) || Boolean.TRUE.equals(coarseGranted)) {
                    checkGeofence();
                } else {
                    tvLocationStatus.setText("Permiso de ubicación denegado.");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvLocationStatus = findViewById(R.id.tvLocationStatus);
        tvMenuSummary = findViewById(R.id.tvMenuSummary);
        tvOrderTotal = findViewById(R.id.tvOrderTotal);
        tvOrderStatus = findViewById(R.id.tvOrderStatus);
        containerMenuItems = findViewById(R.id.containerMenuItems);
        btnCheckRadius = findViewById(R.id.btnCheckRadius);
        btnCreateOrder = findViewById(R.id.btnCreateOrder);

        locationRepository = new LocationRepository(this);
        menuViewModel = new ViewModelProvider(this).get(MenuViewModel.class);
        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);

        btnCheckRadius.setOnClickListener(v -> requestPermissionsAndCheckLocation());
        btnCreateOrder.setOnClickListener(v -> placeSelectedOrder());

        observeViewModels();
        requestPermissionsAndCheckLocation();
    }

    private int dpToPx(int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics()));
    }

    private String getMenuKey(MenuItem item) {
        if (item.getId() != null && !item.getId().isEmpty()) {
            return item.getId();
        }
        return item.getNombre() != null ? item.getNombre() : "";
    }

    private int getSafeQuantity(String key) {
        Integer qty = selectedQuantities.get(key);
        return qty != null ? qty : 0;
    }

    private void requestPermissionsAndCheckLocation() {
        List<String> needed = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS);
        }

        if (!needed.isEmpty()) {
            permissionsLauncher.launch(needed.toArray(new String[0]));
        } else {
            checkGeofence();
        }
    }

    private void checkGeofence() {
        tvLocationStatus.setText("Consultando distancia al local...");
        locationRepository.checkUserWithinRadius(new LocationRepository.GeofenceCallback() {
            @Override
            public void onResult(boolean withinRadius, float distanceMeters) {
                isWithinDeliveryRadius = withinRadius;
                btnCreateOrder.setEnabled(withinRadius);

                float distanceKm = distanceMeters / 1000f;
                if (withinRadius) {
                    tvLocationStatus.setText(String.format(Locale.getDefault(),
                            "Dentro del rango (%.2f km). Pedidos habilitados.", distanceKm));
                } else {
                    tvLocationStatus.setText(String.format(Locale.getDefault(),
                            "Fuera del rango de 3 km (%.2f km).", distanceKm));
                }
            }

            @Override
            public void onError(String errorMessage) {
                isWithinDeliveryRadius = false;
                btnCreateOrder.setEnabled(false);
                tvLocationStatus.setText("Error de ubicación: " + errorMessage);
            }
        });
    }

    private void observeViewModels() {
        menuViewModel.getAvailableMenuItems().observe(this, items -> {
            containerMenuItems.removeAllViews();
            if (items == null || items.isEmpty()) {
                currentMenuItems = new ArrayList<>();
                tvMenuSummary.setText("Menú disponible: 0 platillos (revisa 'menu_items' en Firestore).");
                updateOrderTotal();
                return;
            }

            currentMenuItems = items;
            tvMenuSummary.setText(String.format(Locale.getDefault(),
                    "Elige tus platillos (%d disponibles):", items.size()));

            for (MenuItem item : items) {
                String key = getMenuKey(item);
                int currentQty = getSafeQuantity(key);

                View row = getLayoutInflater().inflate(R.layout.item_menu_dish, containerMenuItems, false);

                ImageView imgFoto = row.findViewById(R.id.imgFoto);
                TextView tvCategoria = row.findViewById(R.id.tvCategoria);
                TextView tvDish = row.findViewById(R.id.tvDish);
                TextView tvDescripcion = row.findViewById(R.id.tvDescripcion);
                Button btnMinus = row.findViewById(R.id.btnMinus);
                TextView tvQty = row.findViewById(R.id.tvQty);
                Button btnPlus = row.findViewById(R.id.btnPlus);

                if (!TextUtils.isEmpty(item.getFoto_url())) {
                    Glide.with(this)
                            .load(item.getFoto_url().trim())
                            .placeholder(R.drawable.ic_restaurant)
                            .error(R.drawable.ic_restaurant)
                            .into(imgFoto);
                } else {
                    imgFoto.setImageResource(R.drawable.ic_restaurant);
                }

                if (!TextUtils.isEmpty(item.getCategoria())) {
                    tvCategoria.setVisibility(View.VISIBLE);
                    tvCategoria.setText(item.getCategoria().trim().toUpperCase(Locale.getDefault()));
                } else {
                    tvCategoria.setVisibility(View.GONE);
                }

                tvDish.setText(String.format(Locale.getDefault(), "%s ($%.2f)",
                        item.getNombre(), item.getPrecio()));

                if (!TextUtils.isEmpty(item.getDescripcion())) {
                    tvDescripcion.setVisibility(View.VISIBLE);
                    tvDescripcion.setText(item.getDescripcion().trim());
                } else {
                    tvDescripcion.setVisibility(View.GONE);
                }

                tvQty.setTag("qty");
                tvQty.setText(String.valueOf(currentQty));

                btnMinus.setOnClickListener(v -> {
                    int qty = getSafeQuantity(key);
                    if (qty > 0) {
                        qty--;
                        selectedQuantities.put(key, qty);
                        tvQty.setText(String.valueOf(qty));
                        updateOrderTotal();
                    }
                });

                btnPlus.setOnClickListener(v -> {
                    int qty = getSafeQuantity(key) + 1;
                    selectedQuantities.put(key, qty);
                    tvQty.setText(String.valueOf(qty));
                    updateOrderTotal();
                });

                containerMenuItems.addView(row);
            }

            updateOrderTotal();
        });

        orderViewModel.getOrderMessage().observe(this, msg -> {
            if (msg != null) {
                tvOrderStatus.setText(msg);
                if (msg.startsWith("Pedido creado:")) {
                    clearSelection();
                }
            }
        });
    }

    private double calculateTotal() {
        double total = 0.0;
        for (MenuItem item : currentMenuItems) {
            int qty = getSafeQuantity(getMenuKey(item));
            if (qty > 0) {
                total += item.getPrecio() * qty;
            }
        }
        return total;
    }

    private void updateOrderTotal() {
        tvOrderTotal.setText(String.format(Locale.getDefault(),
                "Total seleccionado: $%.2f", calculateTotal()));
    }

    private void resetQtyViews(View view) {
        if (view instanceof TextView && "qty".equals(view.getTag())) {
            ((TextView) view).setText("0");
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                resetQtyViews(group.getChildAt(i));
            }
        }
    }

    private void clearSelection() {
        selectedQuantities.clear();
        resetQtyViews(containerMenuItems);
        updateOrderTotal();
    }

    private void placeSelectedOrder() {
        if (!isWithinDeliveryRadius) {
            Toast.makeText(this, "Debes estar dentro de los 3 km para pedir.", Toast.LENGTH_SHORT).show();
            return;
        }

        List<OrderItem> orderItems = new ArrayList<>();
        double total = 0.0;

        for (MenuItem menuItem : currentMenuItems) {
            int qty = getSafeQuantity(getMenuKey(menuItem));
            if (qty > 0) {
                OrderItem orderItem = new OrderItem(
                        getMenuKey(menuItem),
                        menuItem.getNombre(),
                        menuItem.getPrecio(),
                        qty
                );
                orderItems.add(orderItem);
                total += orderItem.getSubtotal();
            }
        }

        if (orderItems.isEmpty()) {
            Toast.makeText(this, "Selecciona al menos un platillo con +", Toast.LENGTH_SHORT).show();
            return;
        }

        Order order = new Order();
        order.setUsuario_id("usuario_demo_1");
        order.setItems(orderItems);
        order.setTotal(total);
        order.setEstatus(Order.STATUS_RECIBIDO);
        order.setTimestamp(Timestamp.now());

        tvOrderStatus.setText(String.format(Locale.getDefault(),
                "Enviando pedido (%d platillos, Total: $%.2f)...", orderItems.size(), total));
        orderViewModel.createOrder(order);
    }
}