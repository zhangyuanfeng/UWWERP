package com.bpt.util;

import java.math.BigDecimal;

public class MatrixUtil {

    // return n-by-n identity matrix I
    public static BigDecimal[][] identity(int n) {
        BigDecimal[][] a = new BigDecimal[n][n];
        for (int i = 0; i < n; i++)
            a[i][i] = new BigDecimal(1);
        return a;
    }

    // return x^T y
    public static BigDecimal dot(BigDecimal[] x, BigDecimal[] y) {
        if (x.length != y.length) throw new RuntimeException("Illegal vector dimensions.");
        BigDecimal sum = new BigDecimal("0");
        for (int i = 0; i < x.length; i++)
            sum = sum.add(x[i].multiply(y[i]));
        return sum;
    }

    // return B = A^T
    public static BigDecimal[][] transpose(BigDecimal[][] a) {
        int m = a.length;
        if (m == 0)
        	return null;
        int n = a[0].length;
        BigDecimal[][] b = new BigDecimal[n][m];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                b[j][i] = a[i][j];
        return b;
    }

    // return c = a + b
    public static BigDecimal[][] add(BigDecimal[][] a, BigDecimal[][] b) {
        int m = a.length;
        int n = a[0].length;
        BigDecimal[][] c = new BigDecimal[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                c[i][j] = a[i][j].add(b[i][j]);
        return c;
    }

    // return c = a - b
    public static BigDecimal[][] subtract(BigDecimal[][] a, BigDecimal[][] b) {
        int m = a.length;
        int n = a[0].length;
        BigDecimal[][] c = new BigDecimal[m][n];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                c[i][j] = a[i][j].subtract(b[i][j]);
        return c;
    }

    // return c = a * b
    public static BigDecimal[][] multiply(BigDecimal[][] a, BigDecimal[][] b) {
        int m1 = a.length;
        int n1 = a[0].length;
        int m2 = b.length;
        int n2 = b[0].length;
        if (n1 != m2) throw new RuntimeException("Illegal matrix dimensions.");
        BigDecimal[][] c = new BigDecimal[m1][n2];
        for (int i = 0; i < m1; i++)
            for (int j = 0; j < n2; j++)
                for (int k = 0; k < n1; k++)
                    c[i][j] =  c[i][j].add(a[i][k].multiply(b[k][j]));
        return c;
    }

    // matrix-vector multiplication (y = A * x)
    public static BigDecimal[] multiply(BigDecimal[][] a, BigDecimal[] x) {
        int m = a.length;
        int n = a[0].length;
        if (x.length != n) throw new RuntimeException("Illegal matrix dimensions.");
        BigDecimal[] y = new BigDecimal[m];
        for (int i = 0; i < m; i++)
            for (int j = 0; j < n; j++)
                y[i] = y[i].add(a[i][j].multiply(x[j]));
        return y;
    }


    // vector-matrix multiplication (y = x^T A)
    public static BigDecimal[] multiply(BigDecimal[] x, BigDecimal[][] a) {
        int m = a.length;
        int n = a[0].length;
        if (x.length != m) throw new RuntimeException("Illegal matrix dimensions.");
        BigDecimal[] y = new BigDecimal[n];
        for (int j = 0; j < n; j++)
            for (int i = 0; i < m; i++)
                y[j] = y[i].add(a[i][j].multiply(x[i]));
        return y;
    }
}