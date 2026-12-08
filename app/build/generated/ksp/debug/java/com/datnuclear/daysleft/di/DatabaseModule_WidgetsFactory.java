package com.datnuclear.daysleft.di;

import com.datnuclear.daysleft.data.DaysLeftDatabase;
import com.datnuclear.daysleft.data.WidgetBindingDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_WidgetsFactory implements Factory<WidgetBindingDao> {
  private final Provider<DaysLeftDatabase> databaseProvider;

  public DatabaseModule_WidgetsFactory(Provider<DaysLeftDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public WidgetBindingDao get() {
    return widgets(databaseProvider.get());
  }

  public static DatabaseModule_WidgetsFactory create(Provider<DaysLeftDatabase> databaseProvider) {
    return new DatabaseModule_WidgetsFactory(databaseProvider);
  }

  public static WidgetBindingDao widgets(DaysLeftDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.widgets(database));
  }
}
