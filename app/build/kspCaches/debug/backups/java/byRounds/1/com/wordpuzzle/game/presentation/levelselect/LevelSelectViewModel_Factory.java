package com.wordpuzzle.game.presentation.levelselect;

import com.wordpuzzle.game.domain.usecase.GetAllLevelProgressUseCase;
import com.wordpuzzle.game.domain.usecase.GetAllLevelsUseCase;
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
public final class LevelSelectViewModel_Factory implements Factory<LevelSelectViewModel> {
  private final Provider<GetAllLevelsUseCase> getAllLevelsUseCaseProvider;

  private final Provider<GetAllLevelProgressUseCase> getAllLevelProgressUseCaseProvider;

  public LevelSelectViewModel_Factory(Provider<GetAllLevelsUseCase> getAllLevelsUseCaseProvider,
      Provider<GetAllLevelProgressUseCase> getAllLevelProgressUseCaseProvider) {
    this.getAllLevelsUseCaseProvider = getAllLevelsUseCaseProvider;
    this.getAllLevelProgressUseCaseProvider = getAllLevelProgressUseCaseProvider;
  }

  @Override
  public LevelSelectViewModel get() {
    return newInstance(getAllLevelsUseCaseProvider.get(), getAllLevelProgressUseCaseProvider.get());
  }

  public static LevelSelectViewModel_Factory create(
      Provider<GetAllLevelsUseCase> getAllLevelsUseCaseProvider,
      Provider<GetAllLevelProgressUseCase> getAllLevelProgressUseCaseProvider) {
    return new LevelSelectViewModel_Factory(getAllLevelsUseCaseProvider, getAllLevelProgressUseCaseProvider);
  }

  public static LevelSelectViewModel newInstance(GetAllLevelsUseCase getAllLevelsUseCase,
      GetAllLevelProgressUseCase getAllLevelProgressUseCase) {
    return new LevelSelectViewModel(getAllLevelsUseCase, getAllLevelProgressUseCase);
  }
}
