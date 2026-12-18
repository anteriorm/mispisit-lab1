CREATE TABLE bracket_matches (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tournament_id BIGINT NOT NULL REFERENCES tournaments(id),
    round_no INTEGER NOT NULL CHECK (round_no > 0),
    match_no INTEGER NOT NULL CHECK (match_no > 0),
    participant_one VARCHAR(80),
    participant_two VARCHAR(80),
    winner VARCHAR(80),
    UNIQUE (tournament_id, round_no, match_no),
    CHECK (winner IS NULL OR (participant_one IS NOT NULL AND participant_two IS NOT NULL
        AND winner IN (participant_one, participant_two)))
);
