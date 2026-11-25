package jp.ecom_plat.saigaitask.service.db;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jakarta.persistence.ManyToOne;

import jp.ecom_plat.saigaitask.service.AbstractService;
import jp.ecom_plat.saigaitask.service.DeleteCascadeResult;
import jp.ecom_plat.saigaitask.service.setupper.ExportService;
import jp.ecom_plat.saigaitask.service.setupper.ExportService.EntityType;
import jp.ecom_plat.saigaitask.util.DatabaseUtil;

import org.junit.runner.RunWith;
import org.seasar.framework.unit.Seasar2;

/**
 * f{@link LocalgovInfoService} のテストクラス
 */
@RunWith(Seasar2.class)
public class LocalgovInfoServiceTest {

	//private LocalgovInfoService localgovInfoService;

	protected static void setUpBeforeClass() throws Exception {
	}

	protected static void tearDownAfterClass() throws Exception {
	}

	protected void setUp() throws Exception {
	}

	protected void tearDown() throws Exception {
	}

	public void testFindById() {
		fail("まだ実装されていません");
	}

	public void testFindValidOrderByID() {
		fail("まだ実装されていません");
	}

	public void testFindAllOrderByID() {
		fail("まだ実装されていません");
	}

	public void testFindByURLAndValid() {
		fail("まだ実装されていません");
	}

	public void testGetLocalgovName() {
		fail("まだ実装されていません");
	}

	public void testGetCountMapOfStringObject() {
		fail("まだ実装されていません");
	}

	public void testFindByConditionMapOfStringObjectStringStringIntegerInteger() {
		fail("まだ実装されていません");
	}

	public void testUpdateLocalgovInfoPropertyNameOfQArray() {
		fail("まだ実装されていません");
	}

	public void testFindByLocalgovinfoid() {
		fail("まだ実装されていません");
	}

	public void testFindCityLocalgovInfo() {
		fail("まだ実装されていません");
	}

	public void testFindCityLocalgovInfoJoinTrackData() {
		fail("まだ実装されていません");
	}

	public void testCheck() {
		fail("まだ実装されていません");
	}

	/**
	 * すべてのエンティティを対象に、
	 * xxxid というフィールドがあれば、それに対応する@ManyToOne が存在するかチェックする
	 */
	public void testCheckAllEntityManyToOne() {
		List<String> errorMsgs = new ArrayList<String>();
		for(Map.Entry<EntityType, List<Class<?>>> entry : ExportService.entitys.entrySet()) {
			List<Class<?>> entitys = entry.getValue();
			for(Class<?> entity : entitys) {
				
				// 自分のIDカラムを持っているエンティティを検索(@OneToMany, @OneToOne)
				// id列名が正しいと限らないので注意！
				String idFieldName = DatabaseUtil.getIdFieldName(entity);
				List<Class<?>> childEntityList = DatabaseUtil.findEntitysByFieldName(idFieldName);
				for(Class<?> childEntity : childEntityList) {
					// check @ManyToOne
					List<Field> fields = findManyToOneField(childEntity, entity);
					if(0<fields.size()) {
						System.out.println(childEntity.getName()+"."+idFieldName+" OK");
						continue;
					}
					else {
						String errorMsg = childEntity.getName()+"."+idFieldName+" missing @ManyToOne";
						System.out.println(errorMsg);
						errorMsgs.add(errorMsg);
					}
				}
			}
		}

		if(0<errorMsgs.size()) {
			System.out.println("=== @ManyToOne check summary ===");
			for(String errorMsg : errorMsgs) {
				System.out.println(errorMsg);
			}
			fail("missing @ManyToOne. count="+errorMsgs.size());
		}
	}

	static List<Field> findManyToOneField(Class<?> target, Class<?> findClass) {
		List<Field> fields = new ArrayList<Field>();
		for(Field field : target.getFields()) {
			if(field.getType()!=findClass) continue;
			if(field.getAnnotation(ManyToOne.class)==null) continue;
			fields.add(field);
		}
		return fields;
	}

	/**
	 * 全てのエンティティに対して {@link AbstractService#deleteCascade(Object, DeleteCascadeResult)} をオーバライドするための、
	 * テンプレートを標準出力に出す。
	 */
	public void testGenerateDeleteCascadeTemplate() {
		for(Map.Entry<EntityType, List<Class<?>>> entry : ExportService.entitys.entrySet()) {
			List<Class<?>> entitys = entry.getValue();
			for(Class<?> entity : entitys) {
				System.out.println("======================================================");
				System.out.println(entity.getName());
				System.out.println(DatabaseUtil.generateDeleteCascadeTemplate(entity)+"\n");
			}
		}
	}

	/**
	 * 全てのエンティティに対して {@link AbstractService#deleteCascade(Object, DeleteCascadeResult)} をオーバライドすべきエンティティが、
	 * オーバライドされていなければ、テンプレートを標準出力に出す。
	 */
	public void testGenerateDeleteCascadeCheck() {
		for(Map.Entry<EntityType, List<Class<?>>> entry : ExportService.entitys.entrySet()) {
			List<Class<?>> entitys = entry.getValue();
			for(Class<?> entity : entitys) {
				@SuppressWarnings("rawtypes")
				Class<? extends AbstractService> serviceClass = DatabaseUtil.getServiceClass(entity);
				try {
					Method method = serviceClass.getMethod("deleteCascade", entity, DeleteCascadeResult.class);
					System.out.println(entity.getSimpleName()+" "+method.getDeclaringClass().getSimpleName());
				} catch(Exception e) {
					System.out.println(entity.getSimpleName()+" not declare");
					String idFieldName = DatabaseUtil.getIdFieldName(entity);
					List<Class<?>> childEntityList = DatabaseUtil.findEntitysByFieldName(idFieldName);
					if(0<childEntityList.size()) {
						System.out.println("======================================================");
						System.out.println(entity.getName());
						System.out.println(DatabaseUtil.generateDeleteCascadeTemplate(entity)+"\n");
					}
				}
			}
		}
	}
}
