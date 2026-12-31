package utam.accounts.pageobjects.impl;

import utam.accounts.pageobjects.RowMenu;
import utam.core.framework.base.PageMarker;
import utam.core.framework.base.BaseRootPageObject;
import utam.core.framework.base.ElementLocation;
import utam.core.framework.base.ElementMarker;
import utam.core.element.BasicElement;
import utam.core.framework.element.BasePageElement;

/**
 * The menu that opens from the arrow at the end of a list row created from JSON
 * resources/utam/accounts/rowMenu.utam.json
 *
 * @author UTAM
 */
@PageMarker.Find(css = ".actionMenu.popupTargetContainer:has(a[title='Delete'])")
public final class RowMenuImpl extends BaseRootPageObject implements RowMenu {

  @ElementMarker.Find(css = "a[title='Delete']")
  private ElementLocation deleteItem;

  /**
   * method getDeleteItemElement
   *
   * @return DeleteItemElement
   */
  final DeleteItemElement getDeleteItemElement() {
    BasicElement root = this.getRootElement();
    return basic(root, this.deleteItem).build(DeleteItemElement.class, DeleteItemElementImpl.class);
  }

  /** Waits for the menu to open and clicks Delete */
  @Override
  public final void chooseDelete() {
    DeleteItemElement deleteItem0 = this.getDeleteItemElement();
    deleteItem0.waitForVisible();
    deleteItem0.click();
  }

  public static class DeleteItemElementImpl extends BasePageElement implements DeleteItemElement {}
}
