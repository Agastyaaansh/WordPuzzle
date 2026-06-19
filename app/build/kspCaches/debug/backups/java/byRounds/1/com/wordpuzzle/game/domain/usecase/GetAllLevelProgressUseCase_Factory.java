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
public final class GetAllLevelProgressUseCase_Factory implements Factory<GetAllLevelProgressUseCase> {
  private final Provider<GameRepository> repositoryProvider;

  public GetAllLevelProgressUseCase_Factory(Provider<GameRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public GetAllLevelProgressUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static GetAllLevelProgressUseCase_Factory create(
      Provider<GameRepository> repositoryProvider) {
    return new GetAllLevelProgressUseCase_Factory(repositoryProvider);
  }

  public static GetAllLevelProgressUseCase newInstance(GameRepository repository) {
    return new GetAllLevelProgressUseCase(repository);
  }
}
