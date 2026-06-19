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
public final class GetAllLevelsUseCase_Factory implements Factory<GetAllLevelsUseCase> {
  private final Provider<GameRepository> repositoryProvider;

  public GetAllLevelsUseCase_Factory(Provider<GameRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public GetAllLevelsUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static GetAllLevelsUseCase_Factory create(Provider<GameRepository> repositoryProvider) {
    return new GetAllLevelsUseCase_Factory(repositoryProvider);
  }

  public static GetAllLevelsUseCase newInstance(GameRepository repository) {
    return new GetAllLevelsUseCase(repository);
  }
}
