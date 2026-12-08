package com.datnuclear.daysleft.ui.legal;

import androidx.lifecycle.SavedStateHandle;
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
public final class LegalViewModel_Factory implements Factory<LegalViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public LegalViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public LegalViewModel get() {
    return newInstance(savedStateHandleProvider.get());
  }

  public static LegalViewModel_Factory create(Provider<SavedStateHandle> savedStateHandleProvider) {
    return new LegalViewModel_Factory(savedStateHandleProvider);
  }

  public static LegalViewModel newInstance(SavedStateHandle savedStateHandle) {
    return new LegalViewModel(savedStateHandle);
  }
}
