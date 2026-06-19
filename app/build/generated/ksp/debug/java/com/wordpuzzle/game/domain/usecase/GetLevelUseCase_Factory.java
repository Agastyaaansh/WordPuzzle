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
public final class GetLevelUseCase_Factory implements Factory<GetLevelUseCase> {
  private final Provider<GameRepository> repositoryProvider;

  public GetLevelUseCase_Factory(Provider<GameRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public GetLevelUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static GetLevelUseCase_Factory create(Provider<GameRepository> repositoryProvider) {
    return new GetLevelUseCase_Factory(repositoryProvider);
  }

  public static GetLevelUseCase newInstance(GameRepository repository) {
    return new GetLevelUseCase(repository);
  }
}
