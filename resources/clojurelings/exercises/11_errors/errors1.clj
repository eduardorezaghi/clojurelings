(ns clojurelings.errors1
  (:require [clojure.test :refer [deftest is]]))

;; Standard JVM exception handling uses `(try ... (catch ExceptionType e ...) (finally ...))`.

;; TODO: Parse string `s` as a long (`Long/parseLong`). If it throws
;; `NumberFormatException` (or `NullPointerException`), return `default-val`.
(defn parse-int-or [s default-val]
  ___)

;; TODO: Run `(f)` inside `try`, and ALWAYS swap `cleaned?` to `true` in `finally`
;; even if `(f)` throws an exception (re-throwing any exception naturally).
(defn with-cleanup [cleaned? f]
  ___)

;; Don't change the tests below!
(deftest try-catch-finally-test
  (is (= 42 (parse-int-or "42" 0)))
  (is (= -1 (parse-int-or "nope" -1)))
  (is (= 0 (parse-int-or nil 0)))
  (let [cleaned? (atom false)]
    (is (= :done (with-cleanup cleaned? (fn [] :done))))
    (is (true? @cleaned?)))
  (let [cleaned? (atom false)]
    (is (thrown? Exception (with-cleanup cleaned? (fn [] (throw (ex-info "boom" {}))))))
    (is (true? @cleaned?))))
