package com.wordpuzzle.game.domain.usecase;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class BuildCrosswordUseCase_Factory implements Factory<BuildCrosswordUseCase> {
  @Override
  public BuildCrosswordUseCase get() {
    return newInstance();
  }

  public static BuildCrosswordUseCase_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static BuildCrosswordUseCase newInstance() {
    return new BuildCrosswordUseCase();
  }

  private static final class InstanceHolder {
    private static final BuildCrosswordUseCase_Factory INSTANCE = new BuildCrosswordUseCase_Factory();
  }
}
