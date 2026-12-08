package com.datnuclear.daysleft.ui.paywall;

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
public final class PaywallViewModel_Factory implements Factory<PaywallViewModel> {
  private final Provider<BillingRepository> billingProvider;

  private final Provider<SettingsStore> settingsProvider;

  public PaywallViewModel_Factory(Provider<BillingRepository> billingProvider,
      Provider<SettingsStore> settingsProvider) {
    this.billingProvider = billingProvider;
    this.settingsProvider = settingsProvider;
  }

  @Override
  public PaywallViewModel get() {
    return newInstance(billingProvider.get(), settingsProvider.get());
  }

  public static PaywallViewModel_Factory create(Provider<BillingRepository> billingProvider,
      Provider<SettingsStore> settingsProvider) {
    return new PaywallViewModel_Factory(billingProvider, settingsProvider);
  }

  public static PaywallViewModel newInstance(BillingRepository billing, SettingsStore settings) {
    return new PaywallViewModel(billing, settings);
  }
}
