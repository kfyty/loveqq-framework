package com.kfyty.loveqq.framework.core.jdbc;

import com.kfyty.loveqq.framework.core.jdbc.transaction.Transaction;
import com.kfyty.loveqq.framework.core.lang.ScopedLocal;
import com.kfyty.loveqq.framework.core.lang.function.ThrowableSupplier;
import lombok.extern.slf4j.Slf4j;

import java.sql.SQLException;

/**
 * 描述: jdbc transaction holder
 *
 * @author kfyty725
 * @date 2021/8/8 12:05
 * @email kfyty725@hotmail.com
 */
@Slf4j
public class TransactionHolder {
    private static final ScopedLocal<Transaction> CURRENT_TRANSACTION = ScopedLocal.create();

    public static Transaction currentTransaction() {
        return currentTransaction(true);
    }

    public static Transaction currentTransaction(boolean valid) {
        Transaction transaction = CURRENT_TRANSACTION.get();
        if (transaction == null && valid) {
            throw new IllegalStateException("The current thread is not bound to the transaction !");
        }
        return transaction;
    }

    public static <T> Object proceedOnTransaction(Transaction transaction, ThrowableSupplier<T> supplier) throws SQLException {
        try {
            return CURRENT_TRANSACTION.callWith(transaction, supplier);
        } catch (Throwable e) {
            throw e instanceof SQLException se ? se : new SQLException(e);
        }
    }
}
