package com.datnuclear.daysleft;

import android.app.Activity;
import android.app.Service;
import android.content.Context;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.hilt.work.HiltWorkerFactory;
import androidx.hilt.work.WorkerAssistedFactory;
import androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.work.ListenableWorker;
import androidx.work.WorkerParameters;
import com.datnuclear.daysleft.billing.BillingRepository;
import com.datnuclear.daysleft.data.DaysLeftDatabase;
import com.datnuclear.daysleft.data.EventDao;
import com.datnuclear.daysleft.data.EventRepository;
import com.datnuclear.daysleft.data.ImageStore;
import com.datnuclear.daysleft.data.SettingsStore;
import com.datnuclear.daysleft.di.DatabaseModule_DatabaseFactory;
import com.datnuclear.daysleft.di.DatabaseModule_EventsFactory;
import com.datnuclear.daysleft.notifications.ReminderWorker;
import com.datnuclear.daysleft.notifications.ReminderWorker_AssistedFactory;
import com.datnuclear.daysleft.ui.RootViewModel;
import com.datnuclear.daysleft.ui.RootViewModel_HiltModules;
import com.datnuclear.daysleft.ui.RootViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.datnuclear.daysleft.ui.RootViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.datnuclear.daysleft.ui.detail.EventDetailViewModel;
import com.datnuclear.daysleft.ui.detail.EventDetailViewModel_HiltModules;
import com.datnuclear.daysleft.ui.detail.EventDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.datnuclear.daysleft.ui.detail.EventDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.datnuclear.daysleft.ui.editor.EventEditorViewModel;
import com.datnuclear.daysleft.ui.editor.EventEditorViewModel_HiltModules;
import com.datnuclear.daysleft.ui.editor.EventEditorViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.datnuclear.daysleft.ui.editor.EventEditorViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.datnuclear.daysleft.ui.eventlist.EventListViewModel;
import com.datnuclear.daysleft.ui.eventlist.EventListViewModel_HiltModules;
import com.datnuclear.daysleft.ui.eventlist.EventListViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.datnuclear.daysleft.ui.eventlist.EventListViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.datnuclear.daysleft.ui.legal.LegalViewModel;
import com.datnuclear.daysleft.ui.legal.LegalViewModel_HiltModules;
import com.datnuclear.daysleft.ui.legal.LegalViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.datnuclear.daysleft.ui.legal.LegalViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.datnuclear.daysleft.ui.onboarding.OnboardingViewModel;
import com.datnuclear.daysleft.ui.onboarding.OnboardingViewModel_HiltModules;
import com.datnuclear.daysleft.ui.onboarding.OnboardingViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.datnuclear.daysleft.ui.onboarding.OnboardingViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.datnuclear.daysleft.ui.paywall.PaywallViewModel;
import com.datnuclear.daysleft.ui.paywall.PaywallViewModel_HiltModules;
import com.datnuclear.daysleft.ui.paywall.PaywallViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.datnuclear.daysleft.ui.paywall.PaywallViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.datnuclear.daysleft.ui.settings.SettingsViewModel;
import com.datnuclear.daysleft.ui.settings.SettingsViewModel_HiltModules;
import com.datnuclear.daysleft.ui.settings.SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.datnuclear.daysleft.ui.settings.SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.datnuclear.daysleft.widget.EventChangeCoordinator;
import com.datnuclear.daysleft.widget.FastWidgetWorker;
import com.datnuclear.daysleft.widget.FastWidgetWorker_AssistedFactory;
import com.datnuclear.daysleft.widget.MidnightUpdateWorker;
import com.datnuclear.daysleft.widget.MidnightUpdateWorker_AssistedFactory;
import com.datnuclear.daysleft.widget.TimeChangeReceiver;
import com.datnuclear.daysleft.widget.TimeChangeReceiver_MembersInjector;
import com.datnuclear.daysleft.widget.WidgetConfigActivity;
import com.datnuclear.daysleft.widget.WidgetConfigActivity_MembersInjector;
import com.datnuclear.daysleft.widget.WidgetRefresher;
import com.datnuclear.daysleft.widget.WidgetSchedule;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.SingleCheck;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerDaysLeftApp_HiltComponents_SingletonC {
  private DaggerDaysLeftApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public DaysLeftApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements DaysLeftApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public DaysLeftApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements DaysLeftApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public DaysLeftApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements DaysLeftApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public DaysLeftApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements DaysLeftApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public DaysLeftApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements DaysLeftApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public DaysLeftApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements DaysLeftApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public DaysLeftApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements DaysLeftApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public DaysLeftApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends DaysLeftApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends DaysLeftApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    FragmentCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends DaysLeftApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends DaysLeftApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    ActivityCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
    }

    @Override
    public void injectWidgetConfigActivity(WidgetConfigActivity widgetConfigActivity) {
      injectWidgetConfigActivity2(widgetConfigActivity);
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(MapBuilder.<String, Boolean>newMapBuilder(8).put(EventDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, EventDetailViewModel_HiltModules.KeyModule.provide()).put(EventEditorViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, EventEditorViewModel_HiltModules.KeyModule.provide()).put(EventListViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, EventListViewModel_HiltModules.KeyModule.provide()).put(LegalViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, LegalViewModel_HiltModules.KeyModule.provide()).put(OnboardingViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, OnboardingViewModel_HiltModules.KeyModule.provide()).put(PaywallViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, PaywallViewModel_HiltModules.KeyModule.provide()).put(RootViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, RootViewModel_HiltModules.KeyModule.provide()).put(SettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SettingsViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @CanIgnoreReturnValue
    private WidgetConfigActivity injectWidgetConfigActivity2(WidgetConfigActivity instance) {
      WidgetConfigActivity_MembersInjector.injectDatabase(instance, singletonCImpl.databaseProvider.get());
      WidgetConfigActivity_MembersInjector.injectSettings(instance, singletonCImpl.settingsStoreProvider.get());
      return instance;
    }
  }

  private static final class ViewModelCImpl extends DaysLeftApp_HiltComponents.ViewModelC {
    private final SavedStateHandle savedStateHandle;

    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    Provider<EventDetailViewModel> eventDetailViewModelProvider;

    Provider<EventEditorViewModel> eventEditorViewModelProvider;

    Provider<EventListViewModel> eventListViewModelProvider;

    Provider<LegalViewModel> legalViewModelProvider;

    Provider<OnboardingViewModel> onboardingViewModelProvider;

    Provider<PaywallViewModel> paywallViewModelProvider;

    Provider<RootViewModel> rootViewModelProvider;

    Provider<SettingsViewModel> settingsViewModelProvider;

    ViewModelCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        SavedStateHandle savedStateHandleParam, ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.savedStateHandle = savedStateHandleParam;
      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.eventDetailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.eventEditorViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.eventListViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.legalViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.onboardingViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.paywallViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.rootViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.settingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(8).put(EventDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (eventDetailViewModelProvider))).put(EventEditorViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (eventEditorViewModelProvider))).put(EventListViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (eventListViewModelProvider))).put(LegalViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (legalViewModelProvider))).put(OnboardingViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (onboardingViewModelProvider))).put(PaywallViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (paywallViewModelProvider))).put(RootViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (rootViewModelProvider))).put(SettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (settingsViewModelProvider))).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.datnuclear.daysleft.ui.detail.EventDetailViewModel
          return (T) new EventDetailViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.eventRepositoryProvider.get(), singletonCImpl.imageStoreProvider.get());

          case 1: // com.datnuclear.daysleft.ui.editor.EventEditorViewModel
          return (T) new EventEditorViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.eventRepositoryProvider.get(), singletonCImpl.settingsStoreProvider.get(), singletonCImpl.imageStoreProvider.get());

          case 2: // com.datnuclear.daysleft.ui.eventlist.EventListViewModel
          return (T) new EventListViewModel(singletonCImpl.eventRepositoryProvider.get(), singletonCImpl.settingsStoreProvider.get(), singletonCImpl.imageStoreProvider.get());

          case 3: // com.datnuclear.daysleft.ui.legal.LegalViewModel
          return (T) new LegalViewModel(viewModelCImpl.savedStateHandle);

          case 4: // com.datnuclear.daysleft.ui.onboarding.OnboardingViewModel
          return (T) new OnboardingViewModel(singletonCImpl.settingsStoreProvider.get());

          case 5: // com.datnuclear.daysleft.ui.paywall.PaywallViewModel
          return (T) new PaywallViewModel(singletonCImpl.billingRepositoryProvider.get(), singletonCImpl.settingsStoreProvider.get());

          case 6: // com.datnuclear.daysleft.ui.RootViewModel
          return (T) new RootViewModel(singletonCImpl.settingsStoreProvider.get());

          case 7: // com.datnuclear.daysleft.ui.settings.SettingsViewModel
          return (T) new SettingsViewModel(singletonCImpl.settingsStoreProvider.get(), singletonCImpl.billingRepositoryProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends DaysLeftApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends DaysLeftApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }
  }

  private static final class SingletonCImpl extends DaysLeftApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    Provider<WidgetRefresher> widgetRefresherProvider;

    Provider<DaysLeftDatabase> databaseProvider;

    Provider<WidgetSchedule> widgetScheduleProvider;

    Provider<FastWidgetWorker_AssistedFactory> fastWidgetWorker_AssistedFactoryProvider;

    Provider<MidnightUpdateWorker_AssistedFactory> midnightUpdateWorker_AssistedFactoryProvider;

    Provider<ReminderWorker_AssistedFactory> reminderWorker_AssistedFactoryProvider;

    Provider<SettingsStore> settingsStoreProvider;

    Provider<EventChangeCoordinator> eventChangeCoordinatorProvider;

    Provider<BillingRepository> billingRepositoryProvider;

    Provider<EventRepository> eventRepositoryProvider;

    Provider<ImageStore> imageStoreProvider;

    SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    EventDao eventDao() {
      return DatabaseModule_EventsFactory.events(databaseProvider.get());
    }

    Map<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>> mapOfStringAndProviderOfWorkerAssistedFactoryOf(
        ) {
      return MapBuilder.<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>>newMapBuilder(3).put("com.datnuclear.daysleft.widget.FastWidgetWorker", ((Provider) (fastWidgetWorker_AssistedFactoryProvider))).put("com.datnuclear.daysleft.widget.MidnightUpdateWorker", ((Provider) (midnightUpdateWorker_AssistedFactoryProvider))).put("com.datnuclear.daysleft.notifications.ReminderWorker", ((Provider) (reminderWorker_AssistedFactoryProvider))).build();
    }

    HiltWorkerFactory hiltWorkerFactory() {
      return WorkerFactoryModule_ProvideFactoryFactory.provideFactory(mapOfStringAndProviderOfWorkerAssistedFactoryOf());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.widgetRefresherProvider = DoubleCheck.provider(new SwitchingProvider<WidgetRefresher>(singletonCImpl, 1));
      this.databaseProvider = DoubleCheck.provider(new SwitchingProvider<DaysLeftDatabase>(singletonCImpl, 3));
      this.widgetScheduleProvider = DoubleCheck.provider(new SwitchingProvider<WidgetSchedule>(singletonCImpl, 2));
      this.fastWidgetWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<FastWidgetWorker_AssistedFactory>(singletonCImpl, 0));
      this.midnightUpdateWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<MidnightUpdateWorker_AssistedFactory>(singletonCImpl, 4));
      this.reminderWorker_AssistedFactoryProvider = SingleCheck.provider(new SwitchingProvider<ReminderWorker_AssistedFactory>(singletonCImpl, 5));
      this.settingsStoreProvider = DoubleCheck.provider(new SwitchingProvider<SettingsStore>(singletonCImpl, 7));
      this.eventChangeCoordinatorProvider = DoubleCheck.provider(new SwitchingProvider<EventChangeCoordinator>(singletonCImpl, 8));
      this.billingRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<BillingRepository>(singletonCImpl, 6));
      this.eventRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<EventRepository>(singletonCImpl, 9));
      this.imageStoreProvider = DoubleCheck.provider(new SwitchingProvider<ImageStore>(singletonCImpl, 10));
    }

    @Override
    public void injectDaysLeftApp(DaysLeftApp daysLeftApp) {
      injectDaysLeftApp2(daysLeftApp);
    }

    @Override
    public void injectTimeChangeReceiver(TimeChangeReceiver timeChangeReceiver) {
      injectTimeChangeReceiver2(timeChangeReceiver);
    }

    @Override
    public SettingsStore settings() {
      return settingsStoreProvider.get();
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    @CanIgnoreReturnValue
    private DaysLeftApp injectDaysLeftApp2(DaysLeftApp instance) {
      DaysLeftApp_MembersInjector.injectWorkerFactory(instance, hiltWorkerFactory());
      DaysLeftApp_MembersInjector.injectBilling(instance, billingRepositoryProvider.get());
      DaysLeftApp_MembersInjector.injectSchedule(instance, widgetScheduleProvider.get());
      return instance;
    }

    @CanIgnoreReturnValue
    private TimeChangeReceiver injectTimeChangeReceiver2(TimeChangeReceiver instance2) {
      TimeChangeReceiver_MembersInjector.injectSchedule(instance2, widgetScheduleProvider.get());
      return instance2;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.datnuclear.daysleft.widget.FastWidgetWorker_AssistedFactory
          return (T) new FastWidgetWorker_AssistedFactory() {
            @Override
            public FastWidgetWorker create(Context context, WorkerParameters params) {
              return new FastWidgetWorker(context, params, singletonCImpl.widgetRefresherProvider.get(), singletonCImpl.widgetScheduleProvider.get());
            }
          };

          case 1: // com.datnuclear.daysleft.widget.WidgetRefresher
          return (T) new WidgetRefresher(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 2: // com.datnuclear.daysleft.widget.WidgetSchedule
          return (T) new WidgetSchedule(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.databaseProvider.get());

          case 3: // com.datnuclear.daysleft.data.DaysLeftDatabase
          return (T) DatabaseModule_DatabaseFactory.database(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 4: // com.datnuclear.daysleft.widget.MidnightUpdateWorker_AssistedFactory
          return (T) new MidnightUpdateWorker_AssistedFactory() {
            @Override
            public MidnightUpdateWorker create(Context context2, WorkerParameters params2) {
              return new MidnightUpdateWorker(context2, params2, singletonCImpl.widgetRefresherProvider.get(), singletonCImpl.widgetScheduleProvider.get());
            }
          };

          case 5: // com.datnuclear.daysleft.notifications.ReminderWorker_AssistedFactory
          return (T) new ReminderWorker_AssistedFactory() {
            @Override
            public ReminderWorker create(Context context3, WorkerParameters params3) {
              return new ReminderWorker(context3, params3, singletonCImpl.eventDao());
            }
          };

          case 6: // com.datnuclear.daysleft.billing.BillingRepository
          return (T) new BillingRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.settingsStoreProvider.get(), singletonCImpl.eventChangeCoordinatorProvider.get());

          case 7: // com.datnuclear.daysleft.data.SettingsStore
          return (T) new SettingsStore(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 8: // com.datnuclear.daysleft.widget.EventChangeCoordinator
          return (T) new EventChangeCoordinator(singletonCImpl.widgetRefresherProvider.get(), singletonCImpl.widgetScheduleProvider.get());

          case 9: // com.datnuclear.daysleft.data.EventRepository
          return (T) new EventRepository(singletonCImpl.eventDao(), singletonCImpl.eventChangeCoordinatorProvider.get());

          case 10: // com.datnuclear.daysleft.data.ImageStore
          return (T) new ImageStore(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
