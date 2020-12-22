package base.shgardi.basestructure.interfaces;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\bf\u0018\u0000*\u0004\b\u0000\u0010\u00012\u00020\u0002J\n\u0010\u0003\u001a\u0004\u0018\u00010\u0004H&J\u000f\u0010\u0005\u001a\u0004\u0018\u00010\u0006H&\u00a2\u0006\u0002\u0010\u0007J\u0019\u0010\b\u001a\u0004\u0018\u00010\u00022\b\u0010\t\u001a\u0004\u0018\u00018\u0000H&\u00a2\u0006\u0002\u0010\n\u00a8\u0006\u000b"}, d2 = {"Lbase/shgardi/basestructure/interfaces/IRule;", "T", "", "getMsgString", "", "getMsgStringRes", "", "()Ljava/lang/Integer;", "validate", "value", "(Ljava/lang/Object;)Ljava/lang/Object;", "BaseStructure_debug"})
public abstract interface IRule<T extends java.lang.Object> {
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object validate(@org.jetbrains.annotations.Nullable()
    T value);
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Integer getMsgStringRes();
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.String getMsgString();
}