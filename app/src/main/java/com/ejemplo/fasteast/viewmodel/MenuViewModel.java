package com.ejemplo.fasteast.viewmodel;

import android.net.Uri;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.ejemplo.fasteast.model.MenuItem;
import com.ejemplo.fasteast.repository.MenuRepository;
import java.util.List;

public class MenuViewModel extends ViewModel {
    private final MenuRepository menuRepository;
    private final MutableLiveData<String> uploadStatus = new MutableLiveData<>();
    private final MutableLiveData<String> uploadedImageUrl = new MutableLiveData<>();

    public MenuViewModel() {
        this.menuRepository = new MenuRepository();
    }

    public LiveData<List<MenuItem>> getAvailableMenuItems() {
        return menuRepository.getAvailableMenuItems();
    }

    public LiveData<String> getUploadStatus() {
        return uploadStatus;
    }

    public LiveData<String> getUploadedImageUrl() {
        return uploadedImageUrl;
    }

    public void uploadDishImage(Uri imageUri) {
        uploadStatus.setValue("Subiendo imagen...");
        menuRepository.uploadDishImage(imageUri, new MenuRepository.UploadCallback() {
            @Override
            public void onSuccess(String downloadUrl) {
                uploadedImageUrl.setValue(downloadUrl);
                uploadStatus.setValue("Imagen subida correctamente");
            }

            @Override
            public void onError(String errorMessage) {
                uploadStatus.setValue("Error al subir imagen: " + errorMessage);
            }
        });
    }
}
