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
public final class UnlockNextLevelUseCase_Factory implements Factory<UnlockNextLevelUseCase> {
  private final Provider<GameRepository> repositoryProvider;

  public UnlockNextLevelUseCase_Factory(Provider<GameRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public UnlockNextLevelUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static UnlockNextLevelUseCase_Factory create(Provider<GameRepository> repositoryProvider) {
    return new UnlockNextLevelUseCase_Factory(repositoryProvider);
  }

  public static UnlockNextLevelUseCase newInstance(GameRepository repository) {
    return new UnlockNextLevelUseCase(repository);
  }
}
