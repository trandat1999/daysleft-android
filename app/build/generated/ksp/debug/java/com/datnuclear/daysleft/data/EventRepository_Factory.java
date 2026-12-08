package com.datnuclear.daysleft.data;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class EventRepository_Factory implements Factory<EventRepository> {
  private final Provider<EventDao> daoProvider;

  private final Provider<EventChangeSink> changesProvider;

  public EventRepository_Factory(Provider<EventDao> daoProvider,
      Provider<EventChangeSink> changesProvider) {
    this.daoProvider = daoProvider;
    this.changesProvider = changesProvider;
  }

  @Override
  public EventRepository get() {
    return newInstance(daoProvider.get(), changesProvider.get());
  }

  public static EventRepository_Factory create(Provider<EventDao> daoProvider,
      Provider<EventChangeSink> changesProvider) {
    return new EventRepository_Factory(daoProvider, changesProvider);
  }

  public static EventRepository newInstance(EventDao dao, EventChangeSink changes) {
    return new EventRepository(dao, changes);
  }
}
