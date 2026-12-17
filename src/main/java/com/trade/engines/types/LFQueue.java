package com.trade.engines.types;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class LFQueue<T> {
    private T[] store;
    private AtomicInteger nextWriteIndex;
    private AtomicInteger nextReadIndex;
    private AtomicInteger numElements;

    @SuppressWarnings("unchecked")
    public LFQueue (int numElements) {
        this.store = (T[]) new Object[numElements];
        this.nextWriteIndex = new AtomicInteger(0);
        this.nextReadIndex = new AtomicInteger(0);
        this.numElements = new AtomicInteger(0);
    }

    public void setElement(int idx, T val) {
        this.store[idx] = val;
    }

    public T getElement(int idx) {
        return this.store[idx];
    }

    public T getNextToWriteTo() {
        return this.getElement(this.nextWriteIndex.get());
    }

    public void setNextWriteIndex(T nextElement) {
        this.setElement(this.nextWriteIndex.get(), nextElement);
    }

    public void updateWriteIndex() {
        this.numElements.incrementAndGet();
        this.nextWriteIndex.set(this.nextWriteIndex.incrementAndGet() % this.size());
    }

    public T getNextToRead() {
        return (
                Objects.equals(this.nextReadIndex, this.nextWriteIndex) ?
                        null :
                        this.getElement(this.nextReadIndex.get()));
    }

    public void updateReadIndex() {
        this.nextReadIndex.set(this.nextReadIndex.incrementAndGet() % this.size());
        this.numElements.decrementAndGet();
    }

    public int getNextReadIndex() {
        return this.nextReadIndex.get();
    }

    public int getNextWriteIndex() {
        return this.nextWriteIndex.get();
    }

    public Integer size() {
        return this.store.length;
    }

    public Integer elementCount() {
        return this.numElements.get();
    }
}
