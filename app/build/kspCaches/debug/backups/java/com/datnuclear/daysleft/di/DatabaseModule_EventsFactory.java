package com.datnuclear.daysleft.di;

import com.datnuclear.daysleft.data.DaysLeftDatabase;
import com.datnuclear.daysleft.data.EventDao;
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
public final class DatabaseModule_EventsFactory implements Factory<EventDao> {
  private final Provider<DaysLeftDatabase> databaseProvider;

  public DatabaseModule_EventsFactory(Provider<DaysLeftDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public EventDao get() {
    return events(databaseProvider.get());
  }

  public static DatabaseModule_EventsFactory create(Provider<DaysLeftDatabase> databaseProvider) {
    return new DatabaseModule_EventsFactory(databaseProvider);
  }

  public static EventDao events(DaysLeftDatabase database) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.events(database));
  }
}
