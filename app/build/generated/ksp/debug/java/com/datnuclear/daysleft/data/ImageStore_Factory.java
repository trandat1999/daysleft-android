package com.datnuclear.daysleft.data;

import android.content.Context;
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
public final class ImageStore_Factory implements Factory<ImageStore> {
  private final Provider<Context> contextProvider;

  public ImageStore_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public ImageStore get() {
    return newInstance(contextProvider.get());
  }

  public static ImageStore_Factory create(Provider<Context> contextProvider) {
    return new ImageStore_Factory(contextProvider);
  }

  public static ImageStore newInstance(Context context) {
    return new ImageStore(context);
  }
}
