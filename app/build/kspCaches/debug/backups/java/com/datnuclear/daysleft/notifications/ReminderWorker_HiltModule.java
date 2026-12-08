package com.datnuclear.daysleft.notifications;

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
    topLevelClass = ReminderWorker.class
)
public interface ReminderWorker_HiltModule {
  @Binds
  @IntoMap
  @StringKey("com.datnuclear.daysleft.notifications.ReminderWorker")
  WorkerAssistedFactory<? extends ListenableWorker> bind(ReminderWorker_AssistedFactory factory);
}
