package base.shgardi.basestructure.data_layer;

import java.lang.System;

@kotlin.Metadata(mv = {1, 1, 16}, bv = {1, 0, 3}, k = 1, d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\b&\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\n\u0010\u0003\u001a\u0004\u0018\u00010\u0004H&J\n\u0010\u0005\u001a\u0004\u0018\u00010\u0001H&J\u000f\u0010\u0006\u001a\u0004\u0018\u00010\u0007H&\u00a2\u0006\u0002\u0010\b\u00a8\u0006\t"}, d2 = {"Lbase/shgardi/basestructure/data_layer/BaseResponseModel;", "", "()V", "getError", "", "getSuccess", "isEmpty", "", "()Ljava/lang/Boolean;", "BaseStructure_debug"})
public abstract class BaseResponseModel {
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Object getSuccess();
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.String getError();
    
    @org.jetbrains.annotations.Nullable()
    public abstract java.lang.Boolean isEmpty();
    
    public BaseResponseModel() {
        super();
    }
}