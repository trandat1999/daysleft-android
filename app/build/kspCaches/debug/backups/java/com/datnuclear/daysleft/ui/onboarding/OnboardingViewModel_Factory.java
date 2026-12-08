package com.datnuclear.daysleft.ui.onboarding;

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
public final class OnboardingViewModel_Factory implements Factory<OnboardingViewModel> {
  private final Provider<SettingsStore> settingsProvider;

  public OnboardingViewModel_Factory(Provider<SettingsStore> settingsProvider) {
    this.settingsProvider = settingsProvider;
  }

  @Override
  public OnboardingViewModel get() {
    return newInstance(settingsProvider.get());
  }

  public static OnboardingViewModel_Factory create(Provider<SettingsStore> settingsProvider) {
    return new OnboardingViewModel_Factory(settingsProvider);
  }

  public static OnboardingViewModel newInstance(SettingsStore settings) {
    return new OnboardingViewModel(settings);
  }
}
