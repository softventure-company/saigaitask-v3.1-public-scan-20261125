package jp.ecom_plat.saigaitask.action.admin;

import static org.seasar.framework.unit.S2Assert.*;

import java.util.Map;

import org.junit.runner.RunWith;
import org.seasar.framework.unit.Seasar2;
import org.seasar.framework.unit.annotation.PostBindFields;

@RunWith(Seasar2.class)
public class GroupInfoActionTest {

	private GroupInfoAction groupInfoAction;

	protected static void setUpBeforeClass() throws Exception {
	}

	protected static void tearDownAfterClass() throws Exception {
	}

	protected void setUp() throws Exception {
	}

	protected void tearDown() throws Exception {
	}


	@PostBindFields
	public void postBindFields() {
	    //@PostBindFieldsであればok

//	    sessionScope.put("user", user);
	}
	public void testIndex() {
		groupInfoAction.index(null, null);
		System.out.println("");
		assertEquals(null, groupInfoAction.session.getAttribute("userId"));
	}

//	public void testJqgridindex() {
//		fail("まだ実装されていません");
//	}
//
//	public void testJqgridedit() {
//		fail("まだ実装されていません");
//	}
//
//	public void testCreateSelectTag() {
//		fail("まだ実装されていません");
//	}

}
