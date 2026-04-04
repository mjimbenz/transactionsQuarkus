package org.dtex.transactions.infrastructure.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.transaction.Transactional;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.infrastructure.entity.TransactionEntity;
import org.dtex.transactions.infrastructure.mapper.TransactionEntityMapper;
import org.dtex.transactions.model.TransactionType;

import org.jboss.logging.Logger;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * Repository responsible for persistence operations for {@link Transaction} aggregates.
 * Uses JPA and converts between domain objects and persistence entities.
 *
 * <p>This class encapsulates all database access for Transactions and ensures
 * that the domain layer remains persistence-agnostic following DDD & Clean Architecture principles.</p>
 */
@ApplicationScoped
public class TransactionRepository {

    private static final Logger LOG = Logger.getLogger(TransactionRepository.class);

    @Inject
    EntityManager em;

    // -----------------------------------------------------------------------
    // SAVE
    // -----------------------------------------------------------------------

    /**
     * Persists a new Transaction in the database.
     */
    @Transactional
    public void save(Transaction transaction) {
        LOG.debugf("Saving transaction id=%s", transaction.getTransactionId());
        em.persist(TransactionEntityMapper.toEntity(transaction));
    }

    // -----------------------------------------------------------------------
    // FIND BY ID
    // -----------------------------------------------------------------------

    /**
     * Retrieves a domain transaction by ID or null if not found.
     */
    public Transaction findById(String id) {
        LOG.debugf("Finding transaction by id=%s", id);
        TransactionEntity e = em.find(TransactionEntity.class, id);
        return e != null ? TransactionEntityMapper.toDomain(e) : null;
    }

    // -----------------------------------------------------------------------
    // FIND ALL
    // -----------------------------------------------------------------------

    /**
     * Retrieves all transactions (use with caution for large datasets).
     */
    public List<Transaction> findAll() {
        LOG.debug("Fetching all transactions");
        return em.createQuery("SELECT t FROM TransactionEntity t", TransactionEntity.class)
                .getResultList()
                .stream()
                .map(TransactionEntityMapper::toDomain)
                .toList();
    }

    // -----------------------------------------------------------------------
    // FILTERED SEARCH
    // -----------------------------------------------------------------------

    /**
     * Performs dynamic filtered search on transactions.
     *
     * @param sourceAccountId optional filter by source account ID
     * @param type            optional filter by TransactionType
     * @param currency        optional filter by currency
     * @param createdAt       optional filter by exact creation date (day-based)
     */
    public List<Transaction> findFiltered(
            String sourceAccountId,
            TransactionType type,
            String currency,
            Date createdAt
    ) {
        LOG.debug("Executing filtered transaction search...");

        StringBuilder jpql = new StringBuilder("SELECT t FROM TransactionEntity t WHERE 1=1 ");

        if (sourceAccountId != null) jpql.append("AND t.sourceAccountId = :sourceAccountId ");
        if (type != null) jpql.append("AND t.transactionType = :type ");
        if (currency != null) jpql.append("AND (t.currency = :currency OR t.sourceCurrency = :currency) ");
        if (createdAt != null) jpql.append("AND FUNCTION('DATE', t.createdAt) = :createdAt ");

        TypedQuery<TransactionEntity> query = em.createQuery(jpql.toString(), TransactionEntity.class);

        if (sourceAccountId != null) query.setParameter("sourceAccountId", sourceAccountId);
        if (type != null) query.setParameter("type", type);
        if (currency != null) query.setParameter("currency", currency);
        if (createdAt != null) {
            LocalDate dateOnly = createdAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            query.setParameter("createdAt", dateOnly);
        }

        return query.getResultList()
                .stream()
                .map(TransactionEntityMapper::toDomain)
                .toList();
    }

    // -----------------------------------------------------------------------
    // SOFT DELETE
    // -----------------------------------------------------------------------

    /**
     * Performs a soft delete, marking the entity as canceled/deleted.
     * Does NOT call domain logic (to avoid side effects).
     *
     * <p>Important: cancellation is different from deletion. This method only
     * marks the record as logically deleted, without invoking domain rules.</p>
     */
    @Transactional
    public void softDelete(String id) {
        LOG.warnf("Soft deleting transaction id=%s", id);

        TransactionEntity e = em.find(TransactionEntity.class, id);
        if (e == null) {
            LOG.warnf("Soft delete ignored: transaction not found id=%s", id);
            return;
        }
        Transaction domain = TransactionEntityMapper.toDomain(e);
        domain.cancel();
        em.merge(domain);
    }

    // -----------------------------------------------------------------------
    // UPDATE
    // -----------------------------------------------------------------------

    /**
     * Updates an existing transaction.
     */
    @Transactional
    public void update(Transaction t) {
        LOG.debugf("Updating transaction id=%s", t.getTransactionId());
        em.merge(TransactionEntityMapper.toEntity(t));
    }
}