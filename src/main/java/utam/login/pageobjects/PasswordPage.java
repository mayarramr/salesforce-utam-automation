package utam.login.pageobjects;

import utam.core.element.Editable;
import utam.core.framework.base.RootPageObject;
import utam.core.element.Clickable;

/**
 * created from JSON resources/utam/login/passwordPage.utam.json
 *
 * @author UTAM
 */
public interface PasswordPage extends RootPageObject {

  /**
   * Types the password and clicks Log In
   *
   * @param passwordText Salesforce password
   */
  void submitPassword(String passwordText);

  interface PasswordElement extends Editable {}

  interface LoginButtonElement extends Clickable {}
}
