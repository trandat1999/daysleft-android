package com.datnuclear.daysleft.billing;

import android.content.Context;
import com.datnuclear.daysleft.data.EventChangeSink;
import com.datnuclear.daysleft.data.SettingsStore;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class BillingRepository_Factory implements Factory<BillingRepository> {
  private final Provider<Context> contextProvider;

  private final Provider<SettingsStore> settingsProvider;

  private final Provider<EventChangeSink> changesProvider;

  public BillingRepository_Factory(Provider<Context> contextProvider,
      Provider<SettingsStore> settingsProvider, Provider<EventChangeSink> changesProvider) {
    this.contextProvider = contextProvider;
    this.settingsProvider = settingsProvider;
    this.changesProvider = changesProvider;
  }

  @Override
  public BillingRepository get() {
    return newInstance(contextProvider.get(), settingsProvider.get(), changesProvider.get());
  }

  public static BillingRepository_Factory create(Provider<Context> contextProvider,
      Provider<SettingsStore> settingsProvider, Provider<EventChangeSink> changesProvider) {
    return new BillingRepository_Factory(contextProvider, settingsProvider, changesProvider);
  }

  public static BillingRepository newInstance(Context context, SettingsStore settings,
      EventChangeSink changes) {
    return new BillingRepository(context, settings, changes);
  }
}
