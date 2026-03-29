package app.ninjin.springboottemplate.application.adapter.out.persistence;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** proxy_approvals テーブルへの MyBatis マッパー。 */
@Mapper
interface ProxyApprovalMapper {

  Long insert(
      @Param("originalUserId") Long originalUserId,
      @Param("proxyUserId") Long proxyUserId,
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate);

  int update(
      @Param("id") Long id,
      @Param("proxyUserId") Long proxyUserId,
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate);

  int delete(@Param("id") Long id);

  @Nullable ProxyApprovalRow findById(@Param("id") Long id);

  List<ProxyApprovalRow> findByOriginalUserId(@Param("originalUserId") Long originalUserId);

  List<ProxyApprovalRow> findActiveByProxyUserId(
      @Param("proxyUserId") Long proxyUserId, @Param("date") LocalDate date);

  boolean existsOverlap(
      @Param("originalUserId") Long originalUserId,
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate,
      @Param("excludeId") @Nullable Long excludeId);

  boolean existsAsOriginalUser(@Param("proxyUserId") Long proxyUserId);
}
