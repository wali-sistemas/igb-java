package co.igb.persistence.facade;

import co.igb.persistence.entity.PackingListRecord;
import co.igb.util.Constants;

import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.persistence.NoResultException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @author jguisao
 */
@Stateless
public class PackingListRecordFacade {
    private static final Logger CONSOLE = Logger.getLogger(PackingListRecordFacade.class.getSimpleName());
    private static final String DB_TYPE_WALI = Constants.DATABASE_TYPE_WALI;
    @EJB
    private PersistenceConf persistenceConf;

    public PackingListRecordFacade() {
    }

    public void create(PackingListRecord packingListRecord, String companyName, boolean testing) {
        persistenceConf.chooseSchema(companyName, testing, DB_TYPE_WALI).persist(packingListRecord);
    }

    public Integer getNextPackingListId(String companyName, boolean testing) {
        StringBuilder sb = new StringBuilder();
        sb.append("select isnull(max(idpacking_list),0)+1 as next from packing_list_record");
        try {
            return (Integer) persistenceConf.chooseSchema(companyName, testing, DB_TYPE_WALI).createNativeQuery(sb.toString()).getSingleResult();
        } catch (Exception e) {
            CONSOLE.log(Level.SEVERE, "Ocurrio un error al obtener el siguiente id para packing list.", e);
            return 0;
        }
    }

    public Integer getTotalBoxNumber(Integer orderNumber, String companyName, boolean testing) {
        if (orderNumber != null && companyName != null && !companyName.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            sb.append("select max(box_number) totalCaj from packing_list_record where order_number = ");
            sb.append(orderNumber);
            try {
                return (Integer) persistenceConf.chooseSchema(companyName, testing, DB_TYPE_WALI).createNativeQuery(sb.toString()).getSingleResult();
            } catch (Exception e) {
                CONSOLE.log(Level.SEVERE, "Ocurrio un error al obtener el total de cajas de empaque para la orden " + orderNumber + ".", e);
                return 0;
            }
        }
        return 0;
    }

    public List<Object[]> listOpenPackingRecords(String username, String companyName, boolean testing) {
        StringBuilder sb = new StringBuilder();
        sb.append("select cast(idpacking_list_record as int)as idpackinglistrecord,cast(idpacking_list as int)as idpackinglist, ");
        sb.append(" cast(order_number as int)as ordernumber,cast(customer_id as varchar(45))as customerid, ");
        sb.append(" cast(customer_name as varchar(100))as customername/*,cast(datetime_packed as date)as datepacked*/, ");
        sb.append(" cast(idpacking_order as int)as idpackingorder,cast(item_code as varchar(20))as item_code, ");
        sb.append(" cast(item_name as varchar(90))as itemname,cast(quantity as int)as qty,cast(bin_abs as int)as binabs, ");
        sb.append(" cast(bin_code as varchar(45))as bincode,cast(box_number as int)as boxnumber,cast(status as varchar(10))as status, ");
        sb.append(" cast(employee as varchar(45))as employee,cast(company_name as varchar(45))as companyname,cast(item_code_father as varchar(20))as itemcodefather ");
        sb.append("from packing_list_record ");
        sb.append("where status='open' and company_name='");
        sb.append(companyName);
        sb.append("' and employee='");
        sb.append(username);
        sb.append("' order by box_number");
        try {
            return persistenceConf.chooseSchema(companyName, testing, DB_TYPE_WALI).createNativeQuery(sb.toString()).getResultList();
        } catch (NoResultException e) {
        } catch (Exception e) {
            CONSOLE.log(Level.SEVERE, "Ocurrio un error al consultar si el empleado tiene un proceso de packing iniciado. ", e);
        }
        return new ArrayList<>();
    }

    public List<String> listBoxesUsedPackingRecords(String username, String companyName, boolean testing) {
        StringBuilder sb = new StringBuilder();
        sb.append("select distinct box_number ");
        sb.append("from packing_list_record where status = 'open' and company_name = '");
        sb.append(companyName);
        sb.append("' and employee = '");
        sb.append(username);
        sb.append("' order by box_number");
        try {
            return persistenceConf.chooseSchema(companyName, testing, DB_TYPE_WALI).createNativeQuery(sb.toString()).getResultList();
        } catch (NoResultException e) {
        } catch (Exception e) {
            CONSOLE.log(Level.SEVERE, "Ocurrio un error al consultar el listado de cajas usadas. ", e);
        }
        return null;
    }

    public List<Object[]> listRecordsRedplas(Integer idPackingOrder, String companyName, boolean testing, boolean openRecordsOnly) {
        StringBuilder sb = new StringBuilder();
        sb.append("select cast(0 as int)as [0],cast(0 as int)as [1],cast(order_number as int)as orderNumber,cast(customer_id as varchar(45))as customerId,cast('' as varchar(1))as [4],cast(datetime_packed as date)as datePacked, ");
        sb.append(" cast(idpacking_order as int)as idPackingOrder,cast(item_code_father as varchar(20))as itemCodeFather,cast(item_name as varchar(90))as itemName, ");
        sb.append(" cast(sum(quantity)as int)as qty,cast(bin_abs as int)as binAbs,cast(bin_code as varchar(45))as binCode,cast(box_number as int)as boxNumber, ");
        sb.append(" cast(status as varchar(10))as status,cast(employee as varchar(45))as employee,cast(company_name as varchar(45))as companyName ");
        sb.append("from packing_list_record ");
        sb.append("where idpacking_order=");
        sb.append(idPackingOrder);
        sb.append(" and status='open' and company_name='");
        sb.append(companyName);
        sb.append("' group by order_number,customer_id,cast(datetime_packed as date),idpacking_order,item_code_father,item_name,bin_abs,bin_code,box_number,status,employee,company_name ");
        sb.append("order by itemCodeFather,bin_abs ");
        try {
            return persistenceConf.chooseSchema(companyName, testing, DB_TYPE_WALI).createNativeQuery(sb.toString()).getResultList();
        } catch (NoResultException e) {
        } catch (Exception e) {
            CONSOLE.log(Level.SEVERE, "Ocurrio un error al consultar los registros de packing. ", e);
        }
        return new ArrayList<>();
    }

    public List<Object[]> listRecords(Integer idPackingOrder, String companyName, boolean testing, boolean openRecordsOnly) {
        StringBuilder sb = new StringBuilder();
        sb.append("select * from packing_list_record where idpacking_order = ");
        sb.append(idPackingOrder);
        if (openRecordsOnly) {
            sb.append(" and status = 'open' ");
        }
        sb.append(" and company_name = '");

        sb.append(companyName);
        sb.append("' order by item_code, bin_abs");
        try {
            return persistenceConf.chooseSchema(companyName, testing, DB_TYPE_WALI).createNativeQuery(sb.toString()).getResultList();
        } catch (NoResultException e) {
        } catch (Exception e) {
            CONSOLE.log(Level.SEVERE, "Ocurrio un error al consultar los registros de packing. ", e);
        }
        return new ArrayList<>();
    }

    public void closePackingOrder(Integer idPackingOrder, String companyName, boolean testing) {
        StringBuilder sb = new StringBuilder();
        sb.append("update packing_list_record set status = 'closed' where company_name = '");
        sb.append(companyName);
        sb.append("' and idpacking_order = ");
        sb.append(idPackingOrder);
        try {
            persistenceConf.chooseSchema(companyName, testing, DB_TYPE_WALI).createNativeQuery(sb.toString()).executeUpdate();
        } catch (Exception e) {
            CONSOLE.log(Level.SEVERE, "Ocurrio un error al cerrar la orden de packing. ", e);
        }
    }

    public void deletePackingOrder(Integer idPackingOrder, String companyName, boolean testing) {
        StringBuilder sb = new StringBuilder();
        sb.append("delete from packing_list_record where company_name = '");
        sb.append(companyName);
        sb.append("' and idpacking_order = ");
        sb.append(idPackingOrder);
        try {
            persistenceConf.chooseSchema(companyName, testing, DB_TYPE_WALI).createNativeQuery(sb.toString()).executeUpdate();
        } catch (Exception e) {
            CONSOLE.log(Level.SEVERE, "Ocurrio un error al eliminar el registro de la orden de packing. ", e);
        }
    }

    public Integer obtainNumberOfBoxes(Integer idPackingList, String companyName, boolean testing) {
        StringBuilder sb = new StringBuilder();
        sb.append("select max(box_number) from packing_list_record where idpacking_order = ");
        sb.append(idPackingList);
        sb.append(" and company_name = '");
        sb.append(companyName);
        sb.append("'");
        try {
            return (Integer) persistenceConf.chooseSchema(companyName, testing, DB_TYPE_WALI).createNativeQuery(sb.toString()).getSingleResult();
        } catch (Exception e) {
            CONSOLE.log(Level.SEVERE, "Ocurrio un error al consultar el numero de cajas por packing list. ", e);
            return 0;
        }
    }

    public Integer getOrdersForPacking(String companyName, boolean testing) {
        StringBuilder sb = new StringBuilder();
        sb.append("select cast(count(order_number)as int)as Packing from packing_order o where o.company_name = '");
        sb.append(companyName);
        sb.append("' and status = 'open'");
        try {
            return (Integer) persistenceConf.chooseSchema(companyName, testing, DB_TYPE_WALI).createNativeQuery(sb.toString()).getSingleResult();
        } catch (NoResultException ex) {
        } catch (Exception e) {
            CONSOLE.log(Level.SEVERE, "Ocurrio un error al consultar el total de ordenes pendientes por packing.", e);
        }
        return 0;
    }
}