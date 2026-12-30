package com.example.orderservice.repository;

import com.example.orderservice.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    @Query("""
            select o from OrderEntity o
            where (:keyword is null
                   or lower(o.orderNo) like lower(concat('%', :keyword, '%'))
                   or lower(o.productName) like lower(concat('%', :keyword, '%')))
              and (:status is null or o.status = :status)
            """)
    Page<OrderEntity> search(@Param("keyword") String keyword,
                             @Param("status") String status,
                             Pageable pageable);

    /**
     * 一次聚合查询完成看板统计，避免多次 count/sum 往返数据库。
     * 聚合函数在空表时可能返回 null，因此使用包装类型接收，由 Service 统一兜底。
     */
    @Query("""
            select count(o) as totalOrders,
                   sum(case when o.status = 'CREATED' then 1 else 0 end) as created,
                   sum(case when o.status = 'PAID' then 1 else 0 end) as paid,
                   sum(case when o.status = 'SHIPPED' then 1 else 0 end) as shipped,
                   sum(case when o.status = 'COMPLETED' then 1 else 0 end) as completed,
                   sum(case when o.status = 'CANCELLED' then 1 else 0 end) as cancelled,
                   sum(case when o.status <> 'CANCELLED' then o.amount else 0 end) as totalAmount
            from OrderEntity o
            """)
    OrderSummary summarize();

    interface OrderSummary {
        long getTotalOrders();

        Long getCreated();

        Long getPaid();

        Long getShipped();

        Long getCompleted();

        Long getCancelled();

        BigDecimal getTotalAmount();
    }
}
