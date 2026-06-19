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
public final class ValidateWordUseCase_Factory implements Factory<ValidateWordUseCase> {
  @Override
  public ValidateWordUseCase get() {
    return newInstance();
  }

  public static ValidateWordUseCase_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static ValidateWordUseCase newInstance() {
    return new ValidateWordUseCase();
  }

  private static final class InstanceHolder {
    private static final ValidateWordUseCase_Factory INSTANCE = new ValidateWordUseCase_Factory();
  }
}
