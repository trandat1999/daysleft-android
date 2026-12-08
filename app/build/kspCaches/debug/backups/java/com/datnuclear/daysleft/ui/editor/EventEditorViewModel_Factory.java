package com.datnuclear.daysleft.ui.editor;

import androidx.lifecycle.SavedStateHandle;
import com.datnuclear.daysleft.data.EventRepository;
import com.datnuclear.daysleft.data.ImageStore;
import com.datnuclear.daysleft.data.SettingsStore;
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
public final class EventEditorViewModel_Factory implements Factory<EventEditorViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<EventRepository> repositoryProvider;

  private final Provider<SettingsStore> settingsProvider;

  private final Provider<ImageStore> imagesProvider;

  public EventEditorViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<EventRepository> repositoryProvider, Provider<SettingsStore> settingsProvider,
      Provider<ImageStore> imagesProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.repositoryProvider = repositoryProvider;
    this.settingsProvider = settingsProvider;
    this.imagesProvider = imagesProvider;
  }

  @Override
  public EventEditorViewModel get() {
    return newInstance(savedStateHandleProvider.get(), repositoryProvider.get(), settingsProvider.get(), imagesProvider.get());
  }

  public static EventEditorViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<EventRepository> repositoryProvider, Provider<SettingsStore> settingsProvider,
      Provider<ImageStore> imagesProvider) {
    return new EventEditorViewModel_Factory(savedStateHandleProvider, repositoryProvider, settingsProvider, imagesProvider);
  }

  public static EventEditorViewModel newInstance(SavedStateHandle savedStateHandle,
      EventRepository repository, SettingsStore settings, ImageStore images) {
    return new EventEditorViewModel(savedStateHandle, repository, settings, images);
  }
}
