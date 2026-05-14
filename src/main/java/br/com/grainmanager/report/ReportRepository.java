package br.com.grainmanager.report;

import br.com.grainmanager.report.projection.*;
import br.com.grainmanager.weighing.session.WeighingSessionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReportRepository extends JpaRepository<WeighingSessionEntity, UUID> {

    // ── R-01 Receita e Custo por Período ─────────────────────────────────────
    // FIX: PostgreSQL não consegue fazer expression-matching quando a expressão
    // contém um parâmetro JDBC ($1). Mesmo com expressão idêntica em SELECT e
    // GROUP BY, o planner a trata como opaca e lança:
    //   "column ws.weighed_at must appear in the GROUP BY clause"
    //
    // Solução definitiva: GROUP BY 1 (posição ordinal).
    // O PostgreSQL agrupa pela coluna 1 do SELECT sem precisar igualar expressões.
    @Query(value = """
            SELECT
                DATE_TRUNC(:groupBy, ws.weighed_at)::date           AS period,
                SUM(ws.total_cost)                                   AS total_cost_brl,
                SUM(ws.total_revenue)                                AS total_revenue_brl,
                SUM(ws.total_revenue - ws.total_cost)                AS gross_profit_brl,
                AVG(ws.profit_margin_pct)                            AS average_margin_pct,
                COUNT(*)                                             AS weighings_count,
                SUM(ws.net_weight_kg) / 1000                         AS total_net_weight_ton
            FROM weighing_session ws
            LEFT JOIN transport_transaction tt ON tt.id = ws.transaction_id
            WHERE ws.weighed_at BETWEEN :from AND :to
              AND (:branchId IS NULL OR tt.branch_id = CAST(:branchId AS uuid))
            GROUP BY 1
            ORDER BY 1
            """, nativeQuery = true)
    List<PeriodReportProjection> findProfitByPeriod(
            @Param("groupBy") String groupBy,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("branchId") String branchId
    );

    // ── R-02 Lucro por Filial ─────────────────────────────────────────────────
    @Query(value = """
            SELECT
                CAST(b.id AS VARCHAR)                                AS branch_id,
                b.name                                               AS branch_name,
                b.state                                              AS branch_state,
                SUM(ws.total_cost)                                   AS total_cost,
                SUM(ws.total_revenue)                                AS total_revenue,
                SUM(ws.total_revenue - ws.total_cost)                AS gross_profit,
                AVG(ws.profit_margin_pct)                            AS average_margin_pct,
                COUNT(*)                                             AS weighings_count,
                SUM(ws.net_weight_kg) / 1000                         AS total_net_weight_ton
            FROM weighing_session ws
            JOIN transport_transaction tt ON tt.id = ws.transaction_id
            JOIN branch b ON b.id = tt.branch_id
            WHERE ws.weighed_at BETWEEN :from AND :to
            GROUP BY b.id, b.name, b.state
            ORDER BY gross_profit DESC
            """, nativeQuery = true)
    List<BranchProfitProjection> findProfitByBranch(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    // ── R-03 Lucro por Tipo de Grão ───────────────────────────────────────────
    // stock_kg é funcional de g.id, mas declaramos explicitamente para o
    // PostgreSQL não reclamar.
    @Query(value = """
            SELECT
                CAST(g.id AS VARCHAR)                                AS grain_type_id,
                g.name                                               AS grain_type_name,
                SUM(ws.total_cost)                                   AS total_cost_brl,
                SUM(ws.total_revenue)                                AS total_revenue_brl,
                SUM(ws.total_revenue - ws.total_cost)                AS gross_profit_brl,
                AVG(ws.profit_margin_pct)                            AS average_margin_pct,
                g.stock_kg                                           AS current_stock_kg,
                COUNT(*)                                             AS weighings_count,
                SUM(ws.net_weight_kg) / 1000                         AS total_net_weight_ton
            FROM weighing_session ws
            JOIN transport_transaction tt ON tt.id = ws.transaction_id
            JOIN grain g ON g.id = tt.grain_id
            WHERE ws.weighed_at BETWEEN :from AND :to
              AND (:branchId IS NULL OR tt.branch_id = CAST(:branchId AS uuid))
            GROUP BY g.id, g.name, g.stock_kg
            ORDER BY gross_profit_brl DESC
            """, nativeQuery = true)
    List<GrainProfitProjection> findProfitByGrain(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("branchId") String branchId
    );

    // ── R-04 Ranking de Caminhões ─────────────────────────────────────────────
    // b.id adicionado ao GROUP BY para garantir unicidade mesmo que dois
    // branches tenham o mesmo nome.
    @Query(value = """
            SELECT
                CAST(tr.id AS VARCHAR)                               AS truck_id,
                tr.license_plate                                     AS license_plate,
                b.name                                               AS branch_name,
                SUM(ws.net_weight_kg) / 1000                         AS total_net_weight_ton,
                COUNT(*)                                             AS trips_count,
                AVG(ws.net_weight_kg) / 1000                         AS avg_net_weight_ton_per_trip,
                SUM(ws.total_revenue)                                AS total_revenue_brl
            FROM weighing_session ws
            JOIN transport_transaction tt ON tt.id = ws.transaction_id
            JOIN truck tr ON tr.id = tt.truck_id
            JOIN branch b ON b.id = tr.branch_id
            WHERE ws.weighed_at BETWEEN :from AND :to
              AND (:branchId IS NULL OR tt.branch_id = CAST(:branchId AS uuid))
            GROUP BY tr.id, tr.license_plate, b.id, b.name
            ORDER BY total_net_weight_ton DESC
            LIMIT :lim
            """, nativeQuery = true)
    List<TruckRankingProjection> findTruckRanking(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("branchId") String branchId,
            @Param("lim") int limit
    );

    // ── R-05 Histórico de Pesagens por Balança ────────────────────────────────
    @Query(value = """
            SELECT
                CAST(ws.id AS VARCHAR)                               AS id,
                ws.license_plate                                     AS license_plate,
                ws.gross_weight_kg                                   AS gross_weight_kg,
                ws.net_weight_kg                                     AS net_weight_kg,
                COALESCE(g.name, 'N/A')                              AS grain_type_name,
                ws.weighed_at                                        AS weighed_at
            FROM weighing_session ws
            LEFT JOIN transport_transaction tt ON tt.id = ws.transaction_id
            LEFT JOIN grain g ON g.id = tt.grain_id
            WHERE ws.scale_id = :scaleId
              AND ws.weighed_at BETWEEN :from AND :to
            ORDER BY ws.weighed_at DESC
            """, nativeQuery = true)
    List<ScaleAuditProjection> findScaleAuditSessions(
            @Param("scaleId") String scaleId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    // ── R-06 Evolução de Estoque ──────────────────────────────────────────────
    // ws.weighed_at::date usado identicamente em SELECT e GROUP BY.
    @Query(value = """
            SELECT
                ws.weighed_at::date                                  AS date,
                SUM(ws.net_weight_kg)                                AS added_kg,
                COUNT(*)                                             AS weighings_count
            FROM weighing_session ws
            JOIN transport_transaction tt ON tt.id = ws.transaction_id
            WHERE tt.grain_id = CAST(:grainId AS uuid)
              AND ws.weighed_at BETWEEN :from AND :to
            GROUP BY ws.weighed_at::date
            ORDER BY 1
            """, nativeQuery = true)
    List<StockEvolutionProjection> findStockEvolution(
            @Param("grainId") String grainId,
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    // ── R-07 Alertas — Sem Transação ──────────────────────────────────────────
    @Query(value = """
            SELECT
                ws.scale_id                                          AS scale_id,
                ws.license_plate                                     AS license_plate,
                ws.weighed_at                                        AS occurred_at,
                ws.gross_weight_kg                                   AS gross_weight_kg
            FROM weighing_session ws
            WHERE ws.transaction_id IS NULL
              AND ws.weighed_at BETWEEN :from AND :to
            ORDER BY ws.weighed_at DESC
            """, nativeQuery = true)
    List<WeightAlertProjection> findNoTransactionAlerts(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    // ── R-07 Alertas — Peso Anômalo ───────────────────────────────────────────
    @Query(value = """
            SELECT
                ws.scale_id                                          AS scale_id,
                ws.license_plate                                     AS license_plate,
                ws.weighed_at                                        AS occurred_at,
                ws.gross_weight_kg                                   AS gross_weight_kg
            FROM weighing_session ws
            WHERE ws.gross_weight_kg > 100000
              AND ws.weighed_at BETWEEN :from AND :to
            ORDER BY ws.weighed_at DESC
            """, nativeQuery = true)
    List<WeightAlertProjection> findAnomalousWeightAlerts(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to
    );

    // ── R-08 Margem Realizada — Resumo ────────────────────────────────────────
    @Query(value = """
            SELECT
                AVG(ws.profit_margin_pct)                            AS average_margin_pct,
                MIN(ws.profit_margin_pct)                            AS min_margin_pct,
                MAX(ws.profit_margin_pct)                            AS max_margin_pct
            FROM weighing_session ws
            LEFT JOIN transport_transaction tt ON tt.id = ws.transaction_id
            WHERE ws.weighed_at BETWEEN :from AND :to
              AND (:grainId  IS NULL OR tt.grain_id  = CAST(:grainId  AS uuid))
              AND (:branchId IS NULL OR tt.branch_id = CAST(:branchId AS uuid))
            """, nativeQuery = true)
    Optional<MarginSummaryProjection> findRealizedMarginSummary(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("grainId") String grainId,
            @Param("branchId") String branchId
    );

    // ── R-08 Margem Realizada — Por Grão ─────────────────────────────────────
    // GROUP BY g.id, g.name: garante unicidade mesmo que dois grãos tenham
    // nomes iguais; COALESCE(g.name, 'N/A') é função determinística de g.name.
    @Query(value = """
            SELECT
                COALESCE(g.name, 'N/A')                              AS grain_type_name,
                AVG(ws.profit_margin_pct)                            AS average_margin_pct,
                SUM(ws.total_revenue - ws.total_cost)                AS total_gross_profit
            FROM weighing_session ws
            LEFT JOIN transport_transaction tt ON tt.id = ws.transaction_id
            LEFT JOIN grain g ON g.id = tt.grain_id
            WHERE ws.weighed_at BETWEEN :from AND :to
              AND (:grainId  IS NULL OR tt.grain_id  = CAST(:grainId  AS uuid))
              AND (:branchId IS NULL OR tt.branch_id = CAST(:branchId AS uuid))
            GROUP BY g.id, g.name
            ORDER BY total_gross_profit DESC
            """, nativeQuery = true)
    List<GrainMarginProjection> findRealizedMarginByGrain(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("grainId") String grainId,
            @Param("branchId") String branchId
    );
}

