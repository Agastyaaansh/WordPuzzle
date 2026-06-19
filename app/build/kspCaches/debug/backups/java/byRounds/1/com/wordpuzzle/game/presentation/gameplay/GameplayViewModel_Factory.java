package com.wordpuzzle.game.presentation.gameplay;

import androidx.lifecycle.SavedStateHandle;
import com.wordpuzzle.game.domain.usecase.BuildCrosswordUseCase;
import com.wordpuzzle.game.domain.usecase.GetLevelProgressUseCase;
import com.wordpuzzle.game.domain.usecase.GetLevelUseCase;
import com.wordpuzzle.game.domain.usecase.ResetLevelUseCase;
import com.wordpuzzle.game.domain.usecase.SaveLevelProgressUseCase;
import com.wordpuzzle.game.domain.usecase.UnlockNextLevelUseCase;
import com.wordpuzzle.game.domain.usecase.ValidateWordUseCase;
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
public final class GameplayViewModel_Factory implements Factory<GameplayViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<GetLevelUseCase> getLevelUseCaseProvider;

  private final Provider<GetLevelProgressUseCase> getLevelProgressUseCaseProvider;

  private final Provider<SaveLevelProgressUseCase> saveLevelProgressUseCaseProvider;

  private final Provider<UnlockNextLevelUseCase> unlockNextLevelUseCaseProvider;

  private final Provider<ResetLevelUseCase> resetLevelUseCaseProvider;

  private final Provider<ValidateWordUseCase> validateWordUseCaseProvider;

  private final Provider<BuildCrosswordUseCase> buildCrosswordUseCaseProvider;

  public GameplayViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<GetLevelUseCase> getLevelUseCaseProvider,
      Provider<GetLevelProgressUseCase> getLevelProgressUseCaseProvider,
      Provider<SaveLevelProgressUseCase> saveLevelProgressUseCaseProvider,
      Provider<UnlockNextLevelUseCase> unlockNextLevelUseCaseProvider,
      Provider<ResetLevelUseCase> resetLevelUseCaseProvider,
      Provider<ValidateWordUseCase> validateWordUseCaseProvider,
      Provider<BuildCrosswordUseCase> buildCrosswordUseCaseProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.getLevelUseCaseProvider = getLevelUseCaseProvider;
    this.getLevelProgressUseCaseProvider = getLevelProgressUseCaseProvider;
    this.saveLevelProgressUseCaseProvider = saveLevelProgressUseCaseProvider;
    this.unlockNextLevelUseCaseProvider = unlockNextLevelUseCaseProvider;
    this.resetLevelUseCaseProvider = resetLevelUseCaseProvider;
    this.validateWordUseCaseProvider = validateWordUseCaseProvider;
    this.buildCrosswordUseCaseProvider = buildCrosswordUseCaseProvider;
  }

  @Override
  public GameplayViewModel get() {
    return newInstance(savedStateHandleProvider.get(), getLevelUseCaseProvider.get(), getLevelProgressUseCaseProvider.get(), saveLevelProgressUseCaseProvider.get(), unlockNextLevelUseCaseProvider.get(), resetLevelUseCaseProvider.get(), validateWordUseCaseProvider.get(), buildCrosswordUseCaseProvider.get());
  }

  public static GameplayViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<GetLevelUseCase> getLevelUseCaseProvider,
      Provider<GetLevelProgressUseCase> getLevelProgressUseCaseProvider,
      Provider<SaveLevelProgressUseCase> saveLevelProgressUseCaseProvider,
      Provider<UnlockNextLevelUseCase> unlockNextLevelUseCaseProvider,
      Provider<ResetLevelUseCase> resetLevelUseCaseProvider,
      Provider<ValidateWordUseCase> validateWordUseCaseProvider,
      Provider<BuildCrosswordUseCase> buildCrosswordUseCaseProvider) {
    return new GameplayViewModel_Factory(savedStateHandleProvider, getLevelUseCaseProvider, getLevelProgressUseCaseProvider, saveLevelProgressUseCaseProvider, unlockNextLevelUseCaseProvider, resetLevelUseCaseProvider, validateWordUseCaseProvider, buildCrosswordUseCaseProvider);
  }

  public static GameplayViewModel newInstance(SavedStateHandle savedStateHandle,
      GetLevelUseCase getLevelUseCase, GetLevelProgressUseCase getLevelProgressUseCase,
      SaveLevelProgressUseCase saveLevelProgressUseCase,
      UnlockNextLevelUseCase unlockNextLevelUseCase, ResetLevelUseCase resetLevelUseCase,
      ValidateWordUseCase validateWordUseCase, BuildCrosswordUseCase buildCrosswordUseCase) {
    return new GameplayViewModel(savedStateHandle, getLevelUseCase, getLevelProgressUseCase, saveLevelProgressUseCase, unlockNextLevelUseCase, resetLevelUseCase, validateWordUseCase, buildCrosswordUseCase);
  }
}
