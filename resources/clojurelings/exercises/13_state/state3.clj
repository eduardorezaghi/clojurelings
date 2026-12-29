(ns clojurelings.state3
  (:require [clojure.test :refer [deftest is]]))

;; When multiple identities must change TOGETHER atomically (like moving money
;; between two bank accounts), use Software Transactional Memory (STM):
;; `ref`, `dosync`, and `alter`.

;; TODO: Transfer `amount` from ref `from-acc` to ref `to-acc` inside `dosync`.
;; If `(< @from-acc amount)`, throw `(ex-info "Insufficient funds" {:balance @from-acc :amount amount})`
;; so neither account changes!
(defn transfer! [from-acc to-acc amount]
  ___)

;; Don't change the tests below!
(deftest stm-refs-test
  (let [alice (ref 100)
        bob   (ref 50)]
    (transfer! alice bob 30)
    (is (= 70 @alice))
    (is (= 80 @bob))
    (is (thrown-with-msg? clojure.lang.ExceptionInfo #"Insufficient funds"
                          (transfer! alice bob 100)))
    ;; Failed transaction rolls back cleanly!
    (is (= 70 @alice))
    (is (= 80 @bob))))
