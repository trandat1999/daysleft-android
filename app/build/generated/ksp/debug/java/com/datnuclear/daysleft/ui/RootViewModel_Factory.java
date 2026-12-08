package com.datnuclear.daysleft.ui;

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
public final class RootViewModel_Factory implements Factory<RootViewModel> {
  private final Provider<SettingsStore> settingsProvider;

  public RootViewModel_Factory(Provider<SettingsStore> settingsProvider) {
    this.settingsProvider = settingsProvider;
  }

  @Override
  public RootViewModel get() {
    return newInstance(settingsProvider.get());
  }

  public static RootViewModel_Factory create(Provider<SettingsStore> settingsProvider) {
    return new RootViewModel_Factory(settingsProvider);
  }

  public static RootViewModel newInstance(SettingsStore settings) {
    return new RootViewModel(settings);
  }
}
