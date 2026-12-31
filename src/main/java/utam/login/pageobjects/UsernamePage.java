package utam.login.pageobjects;

import utam.core.element.Editable;
import utam.core.framework.base.RootPageObject;
import utam.core.element.Clickable;

/**
 * created from JSON resources/utam/login/usernamePage.utam.json
 *
 * @author UTAM
 */
public interface UsernamePage extends RootPageObject {

  /**
   * Types the username and clicks Log In
   *
   * @param usernameText Salesforce username
   */
  void submitUsername(String usernameText);

  interface UsernameElement extends Editable {}

  interface LoginButtonElement extends Clickable {}
}
