package com.datnuclear.daysleft;

import androidx.hilt.work.HiltWorkerFactory;
import com.datnuclear.daysleft.billing.BillingRepository;
import com.datnuclear.daysleft.widget.WidgetSchedule;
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
public final class DaysLeftApp_MembersInjector implements MembersInjector<DaysLeftApp> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  private final Provider<BillingRepository> billingProvider;

  private final Provider<WidgetSchedule> scheduleProvider;

  public DaysLeftApp_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider,
      Provider<BillingRepository> billingProvider, Provider<WidgetSchedule> scheduleProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
    this.billingProvider = billingProvider;
    this.scheduleProvider = scheduleProvider;
  }

  public static MembersInjector<DaysLeftApp> create(
      Provider<HiltWorkerFactory> workerFactoryProvider,
      Provider<BillingRepository> billingProvider, Provider<WidgetSchedule> scheduleProvider) {
    return new DaysLeftApp_MembersInjector(workerFactoryProvider, billingProvider, scheduleProvider);
  }

  @Override
  public void injectMembers(DaysLeftApp instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
    injectBilling(instance, billingProvider.get());
    injectSchedule(instance, scheduleProvider.get());
  }

  @InjectedFieldSignature("com.datnuclear.daysleft.DaysLeftApp.workerFactory")
  public static void injectWorkerFactory(DaysLeftApp instance, HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }

  @InjectedFieldSignature("com.datnuclear.daysleft.DaysLeftApp.billing")
  public static void injectBilling(DaysLeftApp instance, BillingRepository billing) {
    instance.billing = billing;
  }

  @InjectedFieldSignature("com.datnuclear.daysleft.DaysLeftApp.schedule")
  public static void injectSchedule(DaysLeftApp instance, WidgetSchedule schedule) {
    instance.schedule = schedule;
  }
}
