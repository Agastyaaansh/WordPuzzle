package com.wordpuzzle.game.data.repository;

import android.content.Context;
import com.google.gson.Gson;
import com.wordpuzzle.game.data.local.GamePreferencesManager;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "deprecation"
})
public final class GameRepositoryImpl_Factory implements Factory<GameRepositoryImpl> {
  private final Provider<Context> contextProvider;

  private final Provider<GamePreferencesManager> preferencesManagerProvider;

  private final Provider<Gson> gsonProvider;

  public GameRepositoryImpl_Factory(Provider<Context> contextProvider,
      Provider<GamePreferencesManager> preferencesManagerProvider, Provider<Gson> gsonProvider) {
    this.contextProvider = contextProvider;
    this.preferencesManagerProvider = preferencesManagerProvider;
    this.gsonProvider = gsonProvider;
  }

  @Override
  public GameRepositoryImpl get() {
    return newInstance(contextProvider.get(), preferencesManagerProvider.get(), gsonProvider.get());
  }

  public static GameRepositoryImpl_Factory create(Provider<Context> contextProvider,
      Provider<GamePreferencesManager> preferencesManagerProvider, Provider<Gson> gsonProvider) {
    return new GameRepositoryImpl_Factory(contextProvider, preferencesManagerProvider, gsonProvider);
  }

  public static GameRepositoryImpl newInstance(Context context,
      GamePreferencesManager preferencesManager, Gson gson) {
    return new GameRepositoryImpl(context, preferencesManager, gson);
  }
}
