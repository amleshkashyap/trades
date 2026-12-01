package com.trade.engines.types;

import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class LFQueue<T> {
    private ArrayList<T> store;
    private AtomicInteger nextWriteIndex;
    private AtomicInteger nextReadIndex;
    private AtomicInteger numElements;

    public LFQueue (int numElements) {
        this.store = new ArrayList<>(numElements);
        this.nextWriteIndex = new AtomicInteger(0);
        this.nextReadIndex = new AtomicInteger(0);
        this.numElements = new AtomicInteger(0);
    }

    public T getNextToWriteTo() {
        return this.store.get(this.nextWriteIndex.get());
    }

    public void updateWriteIndex() {
        this.nextWriteIndex.set(this.nextWriteIndex.incrementAndGet() % this.numElements.get());
        this.numElements.incrementAndGet();
    }

    public T getNextToRead() {
        return (
                Objects.equals(this.nextReadIndex, this.nextWriteIndex) ?
                        null :
                        this.store.get(this.nextReadIndex.get()));
    }

    public void updateReadIndex() {
        this.nextReadIndex.set(this.nextReadIndex.incrementAndGet() % this.numElements.get());
        this.numElements.decrementAndGet();
    }

    public Integer size() {
        return this.numElements.get();
    }
}
