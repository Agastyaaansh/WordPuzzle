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
public final class GetLevelProgressUseCase_Factory implements Factory<GetLevelProgressUseCase> {
  private final Provider<GameRepository> repositoryProvider;

  public GetLevelProgressUseCase_Factory(Provider<GameRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public GetLevelProgressUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static GetLevelProgressUseCase_Factory create(
      Provider<GameRepository> repositoryProvider) {
    return new GetLevelProgressUseCase_Factory(repositoryProvider);
  }

  public static GetLevelProgressUseCase newInstance(GameRepository repository) {
    return new GetLevelProgressUseCase(repository);
  }
}
