package com.datnuclear.daysleft.ui.detail;

import androidx.lifecycle.SavedStateHandle;
import com.datnuclear.daysleft.data.EventRepository;
import com.datnuclear.daysleft.data.ImageStore;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class EventDetailViewModel_Factory implements Factory<EventDetailViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<EventRepository> repositoryProvider;

  private final Provider<ImageStore> imagesProvider;

  public EventDetailViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<EventRepository> repositoryProvider, Provider<ImageStore> imagesProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.repositoryProvider = repositoryProvider;
    this.imagesProvider = imagesProvider;
  }

  @Override
  public EventDetailViewModel get() {
    return newInstance(savedStateHandleProvider.get(), repositoryProvider.get(), imagesProvider.get());
  }

  public static EventDetailViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<EventRepository> repositoryProvider, Provider<ImageStore> imagesProvider) {
    return new EventDetailViewModel_Factory(savedStateHandleProvider, repositoryProvider, imagesProvider);
  }

  public static EventDetailViewModel newInstance(SavedStateHandle savedStateHandle,
      EventRepository repository, ImageStore images) {
    return new EventDetailViewModel(savedStateHandle, repository, images);
  }
}
