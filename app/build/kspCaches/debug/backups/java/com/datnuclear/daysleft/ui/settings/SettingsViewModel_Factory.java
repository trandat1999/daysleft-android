package com.datnuclear.daysleft.ui.settings;

import com.datnuclear.daysleft.billing.BillingRepository;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<SettingsStore> settingsProvider;

  private final Provider<BillingRepository> billingProvider;

  public SettingsViewModel_Factory(Provider<SettingsStore> settingsProvider,
      Provider<BillingRepository> billingProvider) {
    this.settingsProvider = settingsProvider;
    this.billingProvider = billingProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(settingsProvider.get(), billingProvider.get());
  }

  public static SettingsViewModel_Factory create(Provider<SettingsStore> settingsProvider,
      Provider<BillingRepository> billingProvider) {
    return new SettingsViewModel_Factory(settingsProvider, billingProvider);
  }

  public static SettingsViewModel newInstance(SettingsStore settings, BillingRepository billing) {
    return new SettingsViewModel(settings, billing);
  }
}
