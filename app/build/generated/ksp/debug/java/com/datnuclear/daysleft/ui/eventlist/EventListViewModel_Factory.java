package com.datnuclear.daysleft.ui.eventlist;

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
public final class EventListViewModel_Factory implements Factory<EventListViewModel> {
  private final Provider<EventRepository> repositoryProvider;

  private final Provider<SettingsStore> settingsProvider;

  private final Provider<ImageStore> imagesProvider;

  public EventListViewModel_Factory(Provider<EventRepository> repositoryProvider,
      Provider<SettingsStore> settingsProvider, Provider<ImageStore> imagesProvider) {
    this.repositoryProvider = repositoryProvider;
    this.settingsProvider = settingsProvider;
    this.imagesProvider = imagesProvider;
  }

  @Override
  public EventListViewModel get() {
    return newInstance(repositoryProvider.get(), settingsProvider.get(), imagesProvider.get());
  }

  public static EventListViewModel_Factory create(Provider<EventRepository> repositoryProvider,
      Provider<SettingsStore> settingsProvider, Provider<ImageStore> imagesProvider) {
    return new EventListViewModel_Factory(repositoryProvider, settingsProvider, imagesProvider);
  }

  public static EventListViewModel newInstance(EventRepository repository, SettingsStore settings,
      ImageStore images) {
    return new EventListViewModel(repository, settings, images);
  }
}
