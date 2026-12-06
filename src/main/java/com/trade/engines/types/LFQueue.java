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
        this.numElements = new AtomicInteger(1);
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
        this.nextWriteIndex.set(this.nextWriteIndex.incrementAndGet() % this.numElements.get());
    }

    public T getNextToRead() {
        return (
                Objects.equals(this.nextReadIndex, this.nextWriteIndex) ?
                        null :
                        this.getElement(this.nextReadIndex.get()));
    }

    public void updateReadIndex() {
        this.nextReadIndex.set(this.nextReadIndex.incrementAndGet() % this.numElements.get());
        this.numElements.decrementAndGet();
    }

    public Integer size() {
        return this.numElements.get();
    }
}
