package com.datnuclear.daysleft.widget;

import com.datnuclear.daysleft.data.DaysLeftDatabase;
import com.datnuclear.daysleft.data.SettingsStore;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class WidgetConfigActivity_MembersInjector implements MembersInjector<WidgetConfigActivity> {
  private final Provider<DaysLeftDatabase> databaseProvider;

  private final Provider<SettingsStore> settingsProvider;

  public WidgetConfigActivity_MembersInjector(Provider<DaysLeftDatabase> databaseProvider,
      Provider<SettingsStore> settingsProvider) {
    this.databaseProvider = databaseProvider;
    this.settingsProvider = settingsProvider;
  }

  public static MembersInjector<WidgetConfigActivity> create(
      Provider<DaysLeftDatabase> databaseProvider, Provider<SettingsStore> settingsProvider) {
    return new WidgetConfigActivity_MembersInjector(databaseProvider, settingsProvider);
  }

  @Override
  public void injectMembers(WidgetConfigActivity instance) {
    injectDatabase(instance, databaseProvider.get());
    injectSettings(instance, settingsProvider.get());
  }

  @InjectedFieldSignature("com.datnuclear.daysleft.widget.WidgetConfigActivity.database")
  public static void injectDatabase(WidgetConfigActivity instance, DaysLeftDatabase database) {
    instance.database = database;
  }

  @InjectedFieldSignature("com.datnuclear.daysleft.widget.WidgetConfigActivity.settings")
  public static void injectSettings(WidgetConfigActivity instance, SettingsStore settings) {
    instance.settings = settings;
  }
}
