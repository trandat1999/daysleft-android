package com.datnuclear.daysleft.widget;

import androidx.hilt.work.WorkerAssistedFactory;
import androidx.work.ListenableWorker;
import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.codegen.OriginatingElement;
import dagger.hilt.components.SingletonComponent;
import dagger.multibindings.IntoMap;
import dagger.multibindings.StringKey;
import javax.annotation.processing.Generated;

@Generated("androidx.hilt.AndroidXHiltProcessor")
@Module
@InstallIn(SingletonComponent.class)
@OriginatingElement(
    topLevelClass = FastWidgetWorker.class
)
public interface FastWidgetWorker_HiltModule {
  @Binds
  @IntoMap
  @StringKey("com.datnuclear.daysleft.widget.FastWidgetWorker")
  WorkerAssistedFactory<? extends ListenableWorker> bind(FastWidgetWorker_AssistedFactory factory);
}
