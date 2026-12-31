package utam.login.pageobjects;

import utam.core.element.Editable;
import utam.core.framework.base.RootPageObject;
import utam.core.element.Clickable;

/**
 * created from JSON resources/utam/login/verifyCodePage.utam.json
 *
 * @author UTAM
 */
public interface VerifyCodePage extends RootPageObject {

  /**
   * method getCodeInput
   *
   * @return CodeInputElement
   */
  CodeInputElement getCodeInput();

  /**
   * method getVerifyButton
   *
   * @return VerifyButtonElement
   */
  VerifyButtonElement getVerifyButton();

  interface CodeInputElement extends Editable {}

  interface VerifyButtonElement extends Clickable {}
}
