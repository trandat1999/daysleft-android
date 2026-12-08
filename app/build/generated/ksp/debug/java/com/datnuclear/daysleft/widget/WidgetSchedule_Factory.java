package com.datnuclear.daysleft.widget;

import android.content.Context;
import com.datnuclear.daysleft.data.DaysLeftDatabase;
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
public final class WidgetSchedule_Factory implements Factory<WidgetSchedule> {
  private final Provider<Context> contextProvider;

  private final Provider<DaysLeftDatabase> databaseProvider;

  public WidgetSchedule_Factory(Provider<Context> contextProvider,
      Provider<DaysLeftDatabase> databaseProvider) {
    this.contextProvider = contextProvider;
    this.databaseProvider = databaseProvider;
  }

  @Override
  public WidgetSchedule get() {
    return newInstance(contextProvider.get(), databaseProvider.get());
  }

  public static WidgetSchedule_Factory create(Provider<Context> contextProvider,
      Provider<DaysLeftDatabase> databaseProvider) {
    return new WidgetSchedule_Factory(contextProvider, databaseProvider);
  }

  public static WidgetSchedule newInstance(Context context, DaysLeftDatabase database) {
    return new WidgetSchedule(context, database);
  }
}
