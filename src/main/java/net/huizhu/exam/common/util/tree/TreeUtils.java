package net.huizhu.exam.common.util.tree;



import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TreeUtils {
	//数据库list 转 treeA 
    public static <E extends TreeEntity> List<E> listToTree(Long topId, List<E> entityList) {
        List<E> resultList=new ArrayList<>();

        //获取顶层元素集合
        Long preId;
        for (E entity : entityList) {
        	preId=entity.getParentId();
            if(preId==null||topId.equals(preId)){
                resultList.add(entity);
            }
        }

        //获取每个顶层元素的子数据集合
        for (E entity : resultList) {
            List<E> subList = getSubList(entity.getId(), entityList);
            entity.setChildList(subList.stream().sorted(Comparator.comparing(entity::getSort)).collect(Collectors.toList()));
        }
        return resultList;
    }


    //获取子数据集合
    private  static  <E extends TreeEntity>  List<E> getSubList(Long id, List<E> entityList) {
        List<E> childList=new ArrayList<>();
        Long parentId;

        //子集的直接子对象
        for (E entity : entityList) {
            parentId=entity.getParentId();
            if(id.equals(parentId)){
                childList.add(entity);
            }
        }

        //子集的间接子对象
        for (E entity : childList) {
            List<E> subList = getSubList(entity.getId(), entityList);
            entity.setChildList(subList.stream().sorted(Comparator.comparing(entity::getSort)).collect(Collectors.toList()));
        }

        //递归退出条件
        if(childList.size()==0){
        	return childList;
        }

        return childList;
    }
    /***************************************************************/
    //tree list 转   数据库list
    public static <E extends TreeEntity>  List<E> treeToList(List<E> entityList, String rootId) {
    	List<E> resultList = new ArrayList<>();
    	for (E entity : entityList) {
    		if (entity.getParentId().toString().equals(rootId)) {
            	resultList.add(entity);
                if (ifChilds(entityList, entity.getId())) {//存在子集
                	List<E> childs = new ArrayList<>();
                	if(entity.getChildList() != null)
                	{
                		 childs =  getChildList((List<E>)entity.getChildList(),entity.getId(),childs);
                         resultList.addAll(childs);
                	}
                }
            }
        }
    	return resultList;
    }
    //获取子集
    public static <E extends TreeEntity>  List<E> getChildList(List<E> entityList, Long preId, List<E> reList) {
        for (E entity : entityList) {
        	System.out.println(entity.getId());
            if (entity.getParentId().equals(preId)) {
                reList.add(entity);
                if (ifChilds(entityList, entity.getId())) {
                	if((List<E>)entity.getChildList() != null)
                		getChildList((List<E>)entity.getChildList(), entity.getId(), reList);
                }
            }
        }
        return reList;
    }

    //判断是否存在子集
    public static <E extends TreeEntity> boolean ifChilds(List<E> entityList, Long preId) {
        boolean flag = false;  
        for (E entity : entityList) {  
            if (entity.getChildList()!=null) {  
                flag=true;  
                break;  
            }  
        }  
        return flag;  
    }

}
