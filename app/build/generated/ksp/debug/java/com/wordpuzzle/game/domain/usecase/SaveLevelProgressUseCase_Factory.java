package com.wordpuzzle.game.domain.usecase;

import com.wordpuzzle.game.domain.repository.GameRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "deprecation"
})
public final class SaveLevelProgressUseCase_Factory implements Factory<SaveLevelProgressUseCase> {
  private final Provider<GameRepository> repositoryProvider;

  public SaveLevelProgressUseCase_Factory(Provider<GameRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public SaveLevelProgressUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static SaveLevelProgressUseCase_Factory create(
      Provider<GameRepository> repositoryProvider) {
    return new SaveLevelProgressUseCase_Factory(repositoryProvider);
  }

  public static SaveLevelProgressUseCase newInstance(GameRepository repository) {
    return new SaveLevelProgressUseCase(repository);
  }
}
