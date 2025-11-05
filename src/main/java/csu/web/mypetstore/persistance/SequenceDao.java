package csu.web.mypetstore.persistance;

import csu.web.mypetstore.domain.Sequence;

public interface SequenceDao {

    Sequence getSequence(Sequence sequence);
    void updateSequence(Sequence sequence);

}
