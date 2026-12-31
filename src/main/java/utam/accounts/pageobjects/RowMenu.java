package utam.accounts.pageobjects;

import utam.core.framework.base.RootPageObject;
import utam.core.element.Clickable;

/**
 * The menu that opens from the arrow at the end of a list row created from JSON
 * resources/utam/accounts/rowMenu.utam.json
 *
 * @author UTAM
 */
public interface RowMenu extends RootPageObject {

  /** Waits for the menu to open and clicks Delete */
  void chooseDelete();

  interface DeleteItemElement extends Clickable {}
}
