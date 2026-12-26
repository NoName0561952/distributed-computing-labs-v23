package com.example.sort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveAction;

public final class ParallelMergeSort {
    private ParallelMergeSort() {
    }

    public static <T> List<T> sort(List<T> input, Comparator<? super T> comparator, int threads) {
        if (threads < 1 || threads > 32767) {
            throw new IllegalArgumentException("Thread count must be between 1 and 32767");
        }
        List<T> values = new ArrayList<>(input);
        if (values.size() < 2) {
            return values;
        }
        List<T> buffer = new ArrayList<>(values);
        int partitions = Math.min(threads, values.size());
        var pool = new ForkJoinPool(partitions);
        try {
            pool.invoke(new SortTask<>(values, buffer, comparator, 0, values.size(), partitions));
        } finally {
            pool.shutdown();
        }
        return values;
    }

    private static final class SortTask<T> extends RecursiveAction {
        private final List<T> values;
        private final List<T> buffer;
        private final Comparator<? super T> comparator;
        private final int from;
        private final int to;
        private final int partitions;

        private SortTask(List<T> values, List<T> buffer, Comparator<? super T> comparator,
                         int from, int to, int partitions) {
            this.values = values;
            this.buffer = buffer;
            this.comparator = comparator;
            this.from = from;
            this.to = to;
            this.partitions = partitions;
        }

        @Override
        protected void compute() {
            if (partitions == 1) {
                sortSequentially(from, to);
                return;
            }

            int leftPartitions = partitions / 2;
            int middle = from + (int) ((long) (to - from) * leftPartitions / partitions);
            invokeAll(new SortTask<>(values, buffer, comparator, from, middle, leftPartitions),
                      new SortTask<>(values, buffer, comparator, middle, to, partitions - leftPartitions));
            merge(from, middle, to);
        }

        private void sortSequentially(int start, int end) {
            if (end - start < 2) {
                return;
            }
            int middle = start + (end - start) / 2;
            sortSequentially(start, middle);
            sortSequentially(middle, end);
            merge(start, middle, end);
        }

        private void merge(int start, int middle, int end) {
            for (int i = start; i < end; i++) {
                buffer.set(i, values.get(i));
            }
            int left = start;
            int right = middle;
            for (int i = start; i < end; i++) {
                if (right == end || (left < middle && comparator.compare(buffer.get(left), buffer.get(right)) <= 0)) {
                    values.set(i, buffer.get(left++));
                } else {
                    values.set(i, buffer.get(right++));
                }
            }
        }
    }
}
